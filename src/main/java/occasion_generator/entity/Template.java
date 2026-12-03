package occasion_generator.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "templates")
public class Template {
    @Id
    @Column(length = 30)
    private String id;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(length = 255)
    private String previewImage;

    protected Template() { }

    public Template(String id, String name, String description, String previewImage) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.previewImage = previewImage;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getPreviewImage() { return previewImage; }
}
