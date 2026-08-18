package com.nithin.demo.controller;

import com.nithin.demo.services.AddressLookupException;
import com.nithin.demo.services.AddressParserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api")
public class AddressParserController {

    private final AddressParserService addressParserService;

    public AddressParserController(AddressParserService addressParserService) {
        this.addressParserService = addressParserService;
    }

    @PostMapping("/addresses/parse")
    public ResponseEntity<Map<String, String>> parseAddress(@RequestBody String address) {
        try {
            return ResponseEntity.ok(Map.of("profile", addressParserService.parseAddressToUpp(address)));
        } catch (IllegalArgumentException exception) {
            return error(HttpStatus.BAD_REQUEST, exception.getMessage());
        } catch (IllegalStateException exception) {
            return error(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage());
        } catch (NoSuchElementException exception) {
            return error(HttpStatus.NOT_FOUND, exception.getMessage());
        } catch (AddressLookupException exception) {
            return error(HttpStatus.BAD_GATEWAY, exception.getMessage());
        }
    }

    private ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }
}
