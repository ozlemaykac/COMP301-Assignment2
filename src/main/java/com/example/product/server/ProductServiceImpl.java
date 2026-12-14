package com.example.product.server;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import com.example.product.repository.ProductRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import java.util.Optional;

/**
 * TODO: After defining product.proto and generating sources, extend the
 * generated ProductServiceGrpc.ProductServiceImplBase class.
 *
 * Implement the three RPC methods required by the lab handout:
 * - GetProduct: unary response; use NOT_FOUND for an unknown ID.
 * - GetAvailableProducts: return one response containing available products.
 * - StreamProducts: send available products individually to the observer.
 */
public class ProductServiceImpl extends ProductServiceGrpc.ProductServiceImplBase {

    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    // TODO: Extend the generated service base class and override RPC methods.

    @Override
    public void getProduct(ProductRequest request,
                           StreamObserver<Product> responseObserver) {
        int productId = request.getProductId();

        // Test delay for the deadline exercise.
        /**if (productId == 7) {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                responseObserver.onError(Status.CANCELLED
                        .withDescription("Test delay interrupted")
                        .asRuntimeException());
                return;
            }
        }**/

        Optional<Product> product = repository.findById(productId);

        if (product.isEmpty()) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription("Product not found: " + productId)
                    .asRuntimeException());
            return;
        }

        responseObserver.onNext(product.get());
        responseObserver.onCompleted();
    }

    @Override
    public void getAvailableProducts(
            ProductListRequest request,
            StreamObserver<ProductListResponse> responseObserver) {
        ProductListResponse response = ProductListResponse.newBuilder()
                .addAllProducts(repository.findAvailable())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void streamProducts(ProductListRequest request,
                               StreamObserver<Product> responseObserver) {
        try {
            for (Product product : repository.findAvailable()) {
                responseObserver.onNext(product);
            }
        } catch (RuntimeException exception) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Could not stream available products")
                    .withCause(exception)
                    .asRuntimeException());
            return;
        }

        responseObserver.onCompleted();
    }
}