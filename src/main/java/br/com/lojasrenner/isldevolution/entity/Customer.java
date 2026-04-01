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
@ToString(of = {"id", "identificationDocument"})
@Builder
@Table(name = "CUSTOMER")
public class Customer {

    public static final String SEQUENCE_NAME = "CUSTOMER_SEQ";

    @Id
    @GeneratedValue(generator = SEQUENCE_NAME, strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @Column(name = "IDENTIFICATION_DOCUMENT")
    private String identificationDocument;

    @Column(name = "NAME")
    private String name;

    @Column(name = "PHONE")
    private String phone;

    @Column(name = "EMAIL")
    private String email;

    public static Customer of(final String identificationDocument, final String name, final String phone,
        final String email) {
        return Customer.builder()
            .identificationDocument(identificationDocument)
            .name(name)
            .phone(phone)
            .email(email)
            .build();
    }
}
