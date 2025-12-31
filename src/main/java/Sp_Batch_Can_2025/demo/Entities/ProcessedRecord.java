package Sp_Batch_Can_2025.demo.Entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ProcessedRecord {
    private Spectator spectator;
    private Entry entry;
    private String source;
    private String rawPayload;
}
