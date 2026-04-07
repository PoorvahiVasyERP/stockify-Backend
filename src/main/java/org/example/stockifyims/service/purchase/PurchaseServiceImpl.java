package org.example.stockifyims.service.purchase;

import jakarta.transaction.Transactional;
import org.example.stockifyims.apiresponse.ApiResponse;
import org.example.stockifyims.dto.purchase.PurchaseDTO;
import org.example.stockifyims.entity.ProductVo;
import org.example.stockifyims.entity.PurchaseVo;
import org.example.stockifyims.repository.product.ProductRepository;
import org.example.stockifyims.repository.purchase.PurchaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PurchaseServiceImpl implements PurchaseService {
    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public ResponseEntity savePurchase(PurchaseDTO purchaseDTO) {

        String message = null;
        try {
            PurchaseVo purchase;
            ProductVo product = productRepository.findById(purchaseDTO.getProductId())
                    .orElse(null);

            if (product == null) {
                return ResponseEntity.ok(new ApiResponse(false, 404, "Product not found", null));
            }
            if (purchaseDTO.getPurchaseId() != 0) {
                // UPDATE
                purchase = purchaseRepository.findById(purchaseDTO.getPurchaseId())
                        .orElseThrow(() -> new RuntimeException("Purchase not found"));
            } else {
                // CREATE
                purchase = new PurchaseVo();
            }

            purchase.setProduct(product);
            purchase.setPrice(purchaseDTO.getPrice());
            purchase.setQuantity(purchaseDTO.getQuantity());

            double total = product.getProductPrice() * purchaseDTO.getQuantity();
            purchase.setTotal(total);
            product.setQuantity((int) (product.getQuantity() + purchaseDTO.getQuantity()));
            productRepository.save(product);

            PurchaseVo savedPurchase = purchaseRepository.save(purchase);

            message = (purchaseDTO.getPurchaseId() == 0)
                    ? "Purchase created successfully"
                    : "Purchase updated successfully";

            return ResponseEntity.ok(
                    new ApiResponse(true, 200, message, savedPurchase.getPurchaseId())
            );

        }  catch (Exception e) {
        e.printStackTrace();
        return ResponseEntity.ok(new ApiResponse(false, 500, e.getMessage(), null));
    }
    }

    @Override
    public ResponseEntity<ApiResponse> showPurchaseById(long id) {

        Optional<PurchaseVo> purchase = purchaseRepository.findById(id);

        if (purchase.isPresent()) {
            return ResponseEntity.ok(new ApiResponse(true, 200, "Purchase found", purchase.get()));
        } else {
            return ResponseEntity.ok(
                    new ApiResponse(false, 400, "Purchase not found", null));
        }
    }

    @Override
    public ResponseEntity<ApiResponse> showAllPurchase() {
        return ResponseEntity.ok(new ApiResponse(true, 200, "All Purchase Fetched", purchaseRepository.showActivePurchase()));
    }

    // Process Purchase (update stock + save)
    @Transactional
    @Override
    public PurchaseVo processPurchase(PurchaseVo purchaseVo) {

        ProductVo product = productRepository.findById(
                purchaseVo.getProduct().getProductId()
        ).orElseThrow(() -> new RuntimeException("Product not found"));

        product.setQuantity((int) (product.getQuantity() + purchaseVo.getQuantity()));
        productRepository.save(product);


        purchaseVo.setTotal(purchaseVo.getPrice() * purchaseVo.getQuantity());
        return purchaseRepository.save(purchaseVo);
    }

    // Count purchase
    @Override
    public long countAllPurchase() {
        return purchaseRepository.count();
    }


}
