package br.com.lojasrenner.isldevolution.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "RELEASE_NOTE_VIEW", schema = "ISL_ORDER_OWNER",
        uniqueConstraints = @UniqueConstraint(
                name = "UK_RNV_MATRICULA_MENU_NOTE",
                columnNames = {"MATRICULA", "MENU_NAME", "NOTE_ID"}
        ))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseNoteView {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_release_note_view")
    @SequenceGenerator(name = "seq_release_note_view", sequenceName = "ISL_ORDER_OWNER.SEQ_RELEASE_NOTE_VIEW", allocationSize = 1)
    private Long id;

    @Column(name = "MATRICULA", nullable = false, length = 100)
    private String matricula;

    @Column(name = "MENU_NAME", nullable = false, length = 100)
    private String menuName;

    @Column(name = "NOTE_ID", nullable = false)
    private Long noteId;

    @Column(name = "FIRST_DISPLAY_DATE", nullable = false)
    private LocalDateTime firstDisplayDate;
}
