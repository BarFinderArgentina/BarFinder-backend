package com.tallerwebi.visit;

import com.tallerwebi.branch.MenuItem;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "review")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "rating")
    private Integer rating;

    @Column(name = "comment")
    private String comment;

    @Column(name = "photo_url")
    private String photoUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "visit_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Visit visit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_item_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private MenuItem menuItem;

    // Compatibility getters & setters
    public Integer getPuntaje() { return rating; }
    public void setPuntaje(Integer rating) { this.rating = rating; }

    public String getComentario() { return comment; }
    public void setComentario(String comment) { this.comment = comment; }

    public Visit getVisita() { return visit; }
    public void setVisita(Visit visit) { this.visit = visit; }
}
