package br.com.lojasrenner.isldevolution.entity;

import lombok.*;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
@Builder
@Table(name = "CATEGORY")
public class Category {

    public static final String SEQUENCE_NAME = "CATEGORY_SEQ";

    @Id
    @GeneratedValue(generator = SEQUENCE_NAME, strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    private Integer priority;

    private String description;

    private LocalDateTime created;

}
