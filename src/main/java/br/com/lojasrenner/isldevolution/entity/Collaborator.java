package br.com.lojasrenner.isldevolution.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PrePersist;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import br.com.lojasrenner.isldevolution.converter.CollaboratorProcessStageConverter;
import br.com.lojasrenner.isldevolution.converter.CollaboratorStatusConverter;
import br.com.lojasrenner.isldevolution.enumerate.CollaboratorProcessStage;
import br.com.lojasrenner.isldevolution.enumerate.CollaboratorStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "uid"})
@Builder
@Table(name = "COLLABORATOR")
@DynamicUpdate
@DynamicInsert
public class Collaborator {

    public static final String SEQUENCE_NAME = "COLLABORATOR_SEQ";

    @Id
    @GeneratedValue(generator = SEQUENCE_NAME, strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @Column(name = "UIDD")
    private String uid;

    @Column(name = "NAME")
    private String name;

    @Column(name = "ACTIVE")
    private boolean active;

    @Convert(converter = CollaboratorStatusConverter.class)
    @Column(name = "STATUS")
    private CollaboratorStatus status;

    @Convert(converter = CollaboratorProcessStageConverter.class)
    @Column(name = "PROCESS_STAGE")
    private CollaboratorProcessStage processStage;

    @Column(name = "UPDATE_DATE")
    private LocalDateTime updateDate;

    @PrePersist
    protected void onCreate() {
        setActive(true);
    }

    public static Collaborator of(final String uid) {
        return Collaborator.builder()
            .uid(uid)
            .build();
    }
}