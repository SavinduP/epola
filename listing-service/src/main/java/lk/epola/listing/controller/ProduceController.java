package lk.epola.listing.controller;

import io.swagger.v3.oas.annotations.Operation;
import lk.epola.listing.dto.ProduceResponse;
import lk.epola.listing.service.ProduceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/produce")
public class ProduceController {

    private final ProduceService produceService;

    public ProduceController(ProduceService produceService) {
        this.produceService = produceService;
    }

    @Operation(summary = "Produce catalog", description = "All produce items buyers can pick and sellers can list.")
    @GetMapping
    public List<ProduceResponse> catalog() {
        return produceService.catalog();
    }
}
