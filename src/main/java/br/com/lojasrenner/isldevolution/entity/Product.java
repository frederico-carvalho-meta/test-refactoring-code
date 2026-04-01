package br.com.lojasrenner.isldevolution.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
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
@ToString(of = {"id", "sku"})
@Builder
@Table(name = "PRODUCT")
public class Product {

    public static final String SEQUENCE_NAME = "PRODUCT_SEQ";

    @Id
    @GeneratedValue(generator = SEQUENCE_NAME, strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @Column(name = "SKU")
    private String sku;

    @Column(name = "PARENT_CODE")
    private String parentCode;

    @Column(name = "COLOR")
    private String color;

    @Column(name = "SIZEE")
    private String size;

    @Column(name = "URL_IMAGE_SMALL")
    private String urlImageSmall;

    @Column(name = "DESCRIPTION")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "STORE_ID", foreignKey = @ForeignKey(name = "STORE_ID_FK"))
    private Store store;

    /**
     * @deprecated  Replaced by {@link #category}
     */
    @Deprecated
    @Column(name = "GROUPP")
    private String group;

    @Column(name= "TAG")
    private String tag;

    @ElementCollection
    @CollectionTable(
        name = "product_image",
        joinColumns = @JoinColumn(name = "product_id")
    )
    @Column(name = "URL")
    private List<String> images = new ArrayList<>();

    @Column(name = "BUSINESS_ID")
    private Integer businessId;

    @Column(name = "DIVISION_ID")
    private Integer divisionId;

    @Column(name = "GROUP_ID")
    private Integer groupId;

    @Column(name = "CREATED")
    private LocalDateTime created;

    @Column(name = "EAN")
    private String ean;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CATEGORY_ID", foreignKey = @ForeignKey(name = "PRODUCT_CATEGORY_FK"))
    private Category category;

    @Column(name = "HAS_RFID")
    private boolean hasRfid;

    public static Product of(final String sku) {
        return Product.builder()
            .sku(sku)
            .build();
    }
}
