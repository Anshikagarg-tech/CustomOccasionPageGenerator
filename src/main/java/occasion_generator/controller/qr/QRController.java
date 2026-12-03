package occasion_generator.controller.qr;

import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.google.zxing.WriterException;
import occasion_generator.entity.OccasionPage;
import occasion_generator.service.page.OccasionPageService;
import occasion_generator.service.qr.QRService;

@RestController
@RequestMapping("/api/pages")
public class QRController {
    private final QRService qrService;
    private final OccasionPageService pageService;
    private final String publicBaseUrl;

    public QRController(QRService qrService, OccasionPageService pageService,
                        @Value("${app.public-base-url:http://localhost:8080}") String publicBaseUrl) {
        this.qrService = qrService;
        this.pageService = pageService;
        this.publicBaseUrl = publicBaseUrl.replaceAll("/+$", "");
    }

    @GetMapping(value = "/{id}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getPageQr(@PathVariable Long id) throws WriterException, IOException {
        OccasionPage page = pageService.getEntity(id);
        if (page.getStatus() != occasion_generator.entity.PageStatus.PUBLISHED) {
            return ResponseEntity.badRequest().build();
        }
        byte[] image = qrService.generate(publicBaseUrl + "/p/" + page.getSlug());
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(image);
    }
}
