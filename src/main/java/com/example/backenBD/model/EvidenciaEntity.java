package com.example.backenBD.model;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="evidencias") @Getter @Setter @NoArgsConstructor
public class EvidenciaEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long registroId;
 @Column(nullable=false) private String nombreArchivo;
 @Lob @Column(columnDefinition="MEDIUMBLOB",nullable=false) private byte[] imagen;
}
