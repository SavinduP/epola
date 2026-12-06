package lk.epola.listing.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "produce")
public class Produce extends BaseEntity {

    @Column(nullable = false, unique = true, length = 40)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private ProduceCategory category;

    @Column(nullable = false, length = 30)
    private String icon;

    protected Produce() {
    }

    public Produce(String name, ProduceCategory category, String icon) {
        this.name = name;
        this.category = category;
        this.icon = icon;
    }

    public String getName() {
        return name;
    }

    public ProduceCategory getCategory() {
        return category;
    }

    public String getIcon() {
        return icon;
    }
}
