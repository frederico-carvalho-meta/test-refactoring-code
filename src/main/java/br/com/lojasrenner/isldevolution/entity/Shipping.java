package br.com.lojasrenner.isldevolution.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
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
@Table(name = "SHIPPING")
public class Shipping {

    private static final String SEQUENCE_NAME = "SHIPPING_SEQ";

    @Id
    @GeneratedValue(generator = SEQUENCE_NAME, strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @Column(name = "FIRST_LINE")
    private String firstLine;

    @Column(name = "SECOND_LINE")
    private String secondLine;

    @Column(name = "THIRD_LINE")
    private String thirdLine;

    @Column(name = "FOURTH_LINE")
    private String fourthLine;

    @Column(name = "STREET_NUMBER")
    private String streetNumber;

    @Column(name = "CITY_NAME")
    private String cityName;

    @Column(name = "STATE_NAME")
    private String stateName;

    @Column(name = "COUNTRY_NAME")
    private String countryName;

    @Column(name = "POSTAL_CODE")
    private String postalCode;

    @Column(name = "COMPANY")
    private String company;
}