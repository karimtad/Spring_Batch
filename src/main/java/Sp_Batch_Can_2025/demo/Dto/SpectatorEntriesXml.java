package Sp_Batch_Can_2025.demo.Dto;

import jakarta.xml.bind.annotation.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@XmlRootElement(name = "spectatorEntries")
@XmlAccessorType(XmlAccessType.FIELD)
public class SpectatorEntriesXml {

    @XmlElement(name = "spectatorEntry")
    @Builder.Default
    private List<SpectatorEntryRaw> spectatorEntry = new ArrayList<>();
}
