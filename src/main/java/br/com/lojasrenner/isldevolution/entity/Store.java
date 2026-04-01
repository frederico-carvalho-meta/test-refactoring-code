package br.com.lojasrenner.isldevolution.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PrePersist;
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
@ToString(of = {"id", "code", "company"})
@Builder
@Table(name = "STORE")
public class Store {

    public static final String SEQUENCE_NAME = "STORE_SEQ";

    @Id
    @GeneratedValue(generator = SEQUENCE_NAME, strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @Column(name = "COMPANY")
    private String company;

    @Column(name = "CODE")
    private String code;

    @Column(name = "NAME")
    private String name;

    @Column(name = "ACTIVE")
    private boolean active;

    @Column(name = "LIMIT_ORDER_WAVE")
    private Long limitOrderWave;

    @Column(name = "LIMIT_ITEM_WAVE")
    private Long limitItemWave;

    @Column(name = "ADDRESS")
    private String address;

    @Column(name = "STATE_NAME")
    private String stateName;

    @Column(name = "COUNTRY_NAME")
    private String countryName;

    @Column(name = "POSTAL_CODE")
    private String postalCode;

    @Column(name = "CITY_NAME")
    private String cityName;

    public static Store of(final String company, final String code, final String name, final Long limitOrderWave,
        final Long limitItemWave, final String address, final String stateName, final String countryName,
        final String postalCode, final String cityName) {
        return Store.builder()
            .company(company)
            .code(code)
            .name(name)
            .limitOrderWave(limitOrderWave)
            .limitItemWave(limitItemWave)
            .address(address)
            .stateName(stateName)
            .countryName(countryName)
            .postalCode(postalCode)
            .cityName(cityName)
            .build();
    }

    @PrePersist
    protected void onCreate() {
        setActive(true);
    }
}