package com.nithin.demo;

import com.nithin.demo.services.AddressParserService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class AddressParserServiceTest {

    private final AddressParserService service = new AddressParserService("", "");

    @Test
    void rejectsBlankInputBeforeCallingTheProvider() {
        assertThrows(IllegalArgumentException.class, () -> service.parseAddressToUpp("  "));
    }

    @Test
    void reportsMissingConfigurationWithoutMakingANetworkCall() {
        assertThrows(IllegalStateException.class, () -> service.parseAddressToUpp("100 Example Avenue"));
    }
}
