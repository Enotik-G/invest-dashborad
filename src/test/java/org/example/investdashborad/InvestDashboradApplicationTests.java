package org.example.investdashborad;

import org.example.investdashborad.application.BrokerException;
import org.example.investdashborad.application.BrokerGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "API_T_TOKEN=")
@ExtendWith(OutputCaptureExtension.class)
class InvestDashboradApplicationTests {
    @Autowired
    private BrokerGateway broker;

    @Test
    void measuresFailedCallsWithoutLoggingAccountId(CapturedOutput output) {
        var error = assertThrows(BrokerException.class, () -> broker.getPortfolio("private-test-account"));
        assertEquals(BrokerException.Reason.CONFIGURATION, error.reason());
        assertTrue(output.getOut().contains("operation=getPortfolio success=false durationMs="));
        assertFalse(output.getOut().contains("private-test-account"));
    }
}
