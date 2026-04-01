package br.com.lojasrenner.isldevolution.entity;

import java.time.ZonedDateTime;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Version;

import br.com.lojasrenner.isldevolution.converter.ItemPartialStatusConverter;
import br.com.lojasrenner.isldevolution.enumerate.ItemPartialStatus;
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
@ToString(of = {"id", "status"})
@Builder
@Table(name = "ITEM_PARTIAL")
public class ItemPartial {

    public static final String SEQUENCE_NAME = "ITEM_PARTIAL_SEQ";

    @Id
    @GeneratedValue(generator = SEQUENCE_NAME, strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @Column(name = "ITEM_ID")
    private Long itemId;

    @Convert(converter = ItemPartialStatusConverter.class)
    @Column(name = "STATUS")
    private ItemPartialStatus status;

    @Version
    private long version;

    @Column(name = "LAST_UPDATE")
    private ZonedDateTime lastUpdate;

    @Column(name = "EPC")
    private String epc;

    public static ItemPartial of(Long itemId, ItemPartialStatus status) {
        return ItemPartial.builder()
            .itemId(itemId)
            .status(status)
            .build();
    }

    public void delivered() {
        setStatus(ItemPartialStatus.TAKEN);
    }

    public void expired() {
        setStatus(ItemPartialStatus.EXPIRED);
    }

    public void setStatus(ItemPartialStatus status) {
        if (status != this.getStatus()) {
            setLastUpdate(ZonedDateTime.now());
        }

        this.status = status;
    }
}