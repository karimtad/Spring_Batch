package Sp_Batch_Can_2025.demo.Dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import lombok.*;
import jakarta.xml.bind.annotation.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@XmlAccessorType(XmlAccessType.FIELD)
public class SeatLocationRaw {

    @XmlElement(name="tribune")
    private String tribune;

    @XmlElement(name="bloc")
    private String bloc;

    @XmlElement(name="rang")
    private Integer rang;

    @XmlElement(name="siege")
    private Integer siege;
}
