package com.ghassen.cryptoai.agent;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ghassen.cryptoai.domain.AlertLevel;
import com.ghassen.cryptoai.domain.Direction;
import com.ghassen.cryptoai.domain.Opinion;
import com.ghassen.cryptoai.domain.OpinionTrigger;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OpinionParserTest {

    private final OpinionParser parser = new OpinionParser(new ObjectMapper());

    @Test
    void parsesValidJson() {
        String json = """
                {
                  "symbol": "BTCUSDT",
                  "direction": "bullish",
                  "confidence": 0.7,
                  "horizon": "swing",
                  "key_signals": ["RSI rising", "MACD cross"],
                  "invalidation_level": 64500.5,
                  "target_zones": [70000, 72000],
                  "risk_flags": ["funding hot"],
                  "reasoning": "Aligned across 4h and 1d.",
                  "position_advice": [],
                  "entry_opportunity": null,
                  "alert_level": "signal"
                }
                """;
        Opinion o = parser.parse(json, "BTCUSDT", OpinionTrigger.SCHEDULED, null);
        assertThat(o.getDirection()).isEqualTo(Direction.BULLISH);
        assertThat(o.getConfidence()).isEqualByComparingTo("0.7");
        assertThat(o.getAlertLevel()).isEqualTo(AlertLevel.SIGNAL);
        assertThat(o.getInvalidationLevel()).isEqualByComparingTo("64500.5");
    }

    @Test
    void parsesJsonInsideMarkdownFences() {
        String json = """
                ```json
                {"symbol":"ETHUSDT","direction":"bearish","confidence":0.55,"horizon":"scalp",
                 "key_signals":[],"target_zones":[],"risk_flags":[],"reasoning":"x",
                 "position_advice":[],"alert_level":"info"}
                ```
                """;
        Opinion o = parser.parse(json, "ETHUSDT", OpinionTrigger.SCHEDULED, null);
        assertThat(o.getDirection()).isEqualTo(Direction.BEARISH);
        assertThat(o.getAlertLevel()).isEqualTo(AlertLevel.INFO);
    }

    @Test
    void extractsJsonFromSurroundingText() {
        String text = "Here is my analysis. {\"symbol\":\"BTCUSDT\",\"direction\":\"neutral\","
                + "\"confidence\":0.4,\"horizon\":\"swing\",\"key_signals\":[],\"target_zones\":[],"
                + "\"risk_flags\":[],\"reasoning\":\"meh\",\"position_advice\":[],\"alert_level\":\"info\"} ok";
        Opinion o = parser.parse(text, "BTCUSDT", OpinionTrigger.SCHEDULED, null);
        assertThat(o.getDirection()).isEqualTo(Direction.NEUTRAL);
    }
}
