package br.com.lojasrenner.isldevolution.entity;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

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
@ToString(of = "id")
@Builder
@Table(name = "ITEM")
public class Item {

    public static final String SEQUENCE_NAME = "ITEM_SEQ";

    @Id
    @GeneratedValue(generator = SEQUENCE_NAME, strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @Column(name = "QUANTITY")
    private Long quantity;

    @Column(name = "ORDER_ID")
    private Long orderId;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "PRODUCT_ID", foreignKey = @ForeignKey(name = "ITEM_PRODUCT_FK"))
    private Product product;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "ITEM_ID")
    private List<ItemPartial> itemPartials;

    @Column(name = "GIFT_QUANTITY")
    private Integer giftQuantity;

    @Column(name = "GIFT_QUANTITY_FOUND")
    private Integer giftQuantityFound;

    public static Item of(final Long quantity, final Product product,
                          final Long orderId, final Integer giftQuantity,
                          final Integer giftQuantityFound) {
        return Item.builder()
            .quantity(quantity)
            .product(product)
            .orderId(orderId)
            .giftQuantity(giftQuantity)
            .giftQuantityFound(giftQuantityFound)
            .build();
    }
}

