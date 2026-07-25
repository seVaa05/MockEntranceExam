package rs.ac.bg.fon.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.bg.fon.backend.dto.PriceListDto;
import rs.ac.bg.fon.backend.services.PriceListService;

import java.net.URI;
import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/price-lists")
public class PriceListController {

    private final PriceListService priceListService;

    public PriceListController(PriceListService priceListService) {
        this.priceListService = priceListService;
    }

    @PostMapping
    public ResponseEntity<PriceListDto> createPriceList(@RequestBody PriceListDto priceListDto) {
        PriceListDto savedPriceList = priceListService.createPriceList(priceListDto);
        return ResponseEntity.created(URI.create("/api/price-lists/" + savedPriceList.getId())).body(savedPriceList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PriceListDto> getPriceListById(@PathVariable Long id) {
        return ResponseEntity.ok(priceListService.getPriceListById(id));
    }

    @GetMapping
    public ResponseEntity<List<PriceListDto>> getAllPriceLists() {
        return ResponseEntity.ok(priceListService.getAllPriceLists());
    }

    @PutMapping("/{id}")
    public ResponseEntity<PriceListDto> updatePriceList(@PathVariable Long id, @RequestBody PriceListDto priceListDto) {
        return ResponseEntity.ok(priceListService.updatePriceList(id, priceListDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePriceList(@PathVariable Long id) {
        priceListService.deletePriceList(id);
        return ResponseEntity.noContent().build();
    }
}
