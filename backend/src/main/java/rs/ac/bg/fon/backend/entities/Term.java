package rs.ac.bg.fon.backend.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import rs.ac.bg.fon.backend.enumeration.Exam;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "term")
public class Term {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "administrator_id", nullable = false)
    private Administrator administrator;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "address", nullable = false, length = 100)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(name = "exam", nullable = false, length = 20)
    private Exam exam;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    public Term() {
    }

    public Term(Long id, Administrator administrator, Instant startsAt, String address, Exam exam, BigDecimal price) {
        this.id = id;
        this.administrator = administrator;
        this.startsAt = startsAt;
        this.address = address;
        this.exam = exam;
        this.price = price;
    }
}
