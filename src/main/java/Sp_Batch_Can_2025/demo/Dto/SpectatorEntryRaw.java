package Sp_Batch_Can_2025.demo.Dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@XmlRootElement(name = "spectatorEntry")
@XmlAccessorType(XmlAccessType.FIELD)
public class SpectatorEntryRaw {

    @XmlElement(name="spectatorId")
    private String spectatorId;

    @XmlElement(name="matchId")
    private String matchId;

    @XmlElement(name="entryTime")
    private String entryTime;

    @XmlElement(name="gate")
    private String gate;

    @XmlElement(name="ticketNumber")
    private String ticketNumber;

    @XmlElement(name="age")
    private Integer age;

    @XmlElement(name="nationality")
    private String nationality;

    @XmlElement(name="ticketType")
    private String ticketType;

    @XmlElement(name="seatLocation")
    private SeatLocationRaw seatLocation;
}
