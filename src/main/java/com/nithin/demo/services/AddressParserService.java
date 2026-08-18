package com.nithin.demo.services;

import com.github.davidmoten.geo.GeoHash;
import com.smartystreets.api.ClientBuilder;
import com.smartystreets.api.exceptions.SmartyException;
import com.smartystreets.api.us_street.Candidate;
import com.smartystreets.api.us_street.Client;
import com.smartystreets.api.us_street.Lookup;
import com.smartystreets.api.us_street.MatchType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Converts a verified United States address into a compact parcel-profile value.
 */
@Service
public class AddressParserService {

    private final Client client;

    public AddressParserService(
            @Value("${address-verification.auth-id:}") String authId,
            @Value("${address-verification.auth-token:}") String authToken
    ) {
        this.client = authId.isBlank() || authToken.isBlank()
                ? null
                : new ClientBuilder(authId, authToken).buildUsStreetApiClient();
    }

    public String parseAddressToUpp(String address) {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("An address is required.");
        }
        if (client == null) {
            throw new IllegalStateException("Address verification is not configured.");
        }

        Lookup lookup = new Lookup();
        lookup.setStreet(address.trim());
        lookup.setMatch(MatchType.ENHANCED);

        try {
            client.send(lookup);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new AddressLookupException("Address verification could not be completed.", exception);
        } catch (IOException | SmartyException exception) {
            throw new AddressLookupException("Address verification could not be completed.", exception);
        }

        List<Candidate> results = lookup.getResult();
        if (results.isEmpty()) {
            throw new NoSuchElementException("No verified address was found.");
        }

        return formatProfile(results.get(0));
    }

    private String formatProfile(Candidate candidate) {
        String countyFips = candidate.getMetadata().getCountyFips();
        if (countyFips == null || countyFips.length() < 3) {
            throw new AddressLookupException("The verified address did not include county information.");
        }

        String zipCode = required(candidate.getComponents().getZipCode(), "postal code");
        String primaryNumber = required(candidate.getComponents().getPrimaryNumber(), "street number");
        String plus4 = candidate.getComponents().getPlus4Code();
        String suite = defaultValue(candidate.getComponents().getSecondaryNumber(), "0000");
        String zipPlus4 = plus4 == null || plus4.isBlank() ? zipCode : zipCode + "-" + plus4;
        String locationHash = GeoHash.encodeHash(
                candidate.getMetadata().getLatitude(),
                candidate.getMetadata().getLongitude(),
                10
        );

        return String.join(
                "-",
                "1",
                countyFips.substring(0, 2),
                countyFips.substring(2),
                zipPlus4,
                locationHash,
                primaryNumber,
                suite,
                propertyType(candidate.getMetadata().getRdi())
        );
    }

    private String required(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new AddressLookupException("The verified address did not include a " + label + ".");
        }
        return value;
    }

    private String defaultValue(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private String propertyType(String value) {
        if ("Residential".equalsIgnoreCase(value)) {
            return "R";
        }
        if ("Commercial".equalsIgnoreCase(value)) {
            return "C";
        }
        return "";
    }
}
