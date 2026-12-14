package com.example.product.client;

import java.util.Iterator;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.concurrent.TimeUnit;

/**
 * TODO: Connect to localhost:9090 using a ManagedChannel and generated stub(s).
 * Implement the unary calls, NOT_FOUND handling, a two-second deadline,
 * server-streaming consumption and graceful channel shutdown.
 */
public class ProductClient {

    public static final String HOST = "localhost";
    public static final int PORT = 9090;

    public static void main(String[] args) throws Exception {
        // TODO: Create ManagedChannel.
        ManagedChannel channel = ManagedChannelBuilder.forAddress(HOST, PORT)
                .usePlaintext()
                .build();

        try {
            // TODO: Create generated blocking/asynchronous stub(s).
            ProductServiceGrpc.ProductServiceBlockingStub stub =
                    ProductServiceGrpc.newBlockingStub(channel);

            // TODO: Test GetProduct and GetAvailableProducts.
            System.out.println("Product lookups");
            for (int productId : new int[]{1, 2, 3}) {
                ProductRequest request = ProductRequest.newBuilder()
                        .setProductId(productId)
                        .build();

                printProduct(stub.getProduct(request));
            }

            System.out.println("\nAvailable products");
            ProductListResponse response = stub.getAvailableProducts(
                    ProductListRequest.getDefaultInstance()
            );

            for (Product product : response.getProductsList()) {
                printProduct(product);
            }

            // TODO: Test NOT_FOUND and withDeadlineAfter(2, TimeUnit.SECONDS).
            ProductRequest missingProductRequest = ProductRequest.newBuilder()
                    .setProductId(999)
                    .build();

            try {
                stub.getProduct(missingProductRequest);
                throw new IllegalStateException("Expected NOT_FOUND for product ID 999");
            } catch (StatusRuntimeException exception) {
                if (exception.getStatus().getCode() != Status.Code.NOT_FOUND) {
                    throw exception;
                }

                System.out.println("Missing product test passed: "
                        + exception.getStatus().getCode());
            }

            /*
            ProductRequest deadlineRequest = ProductRequest.newBuilder()
                    .setProductId(7)
                    .build();

            try {
                stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                        .getProduct(deadlineRequest);
                throw new IllegalStateException("Expected DEADLINE_EXCEEDED");
            } catch (StatusRuntimeException exception) {
                if (exception.getStatus().getCode() != Status.Code.DEADLINE_EXCEEDED) {
                    throw exception;
                }

                System.out.println("Deadline test passed: "
                        + exception.getStatus().getCode());
            }
            */

            // TODO: Consume StreamProducts and display products as they arrive.
            System.out.println("\nStreamed products");
            Iterator<Product> streamedProducts =
                    stub.streamProducts(ProductListRequest.getDefaultInstance());

            while (streamedProducts.hasNext()) {
                Product product = streamedProducts.next();
                printProduct(product);
            }

            // Task 5.1: Serialize and deserialize a ProductRequest.
            System.out.println("\nProtobuf serialization");

            ProductRequest requestToSerialize = ProductRequest.newBuilder()
                    .setProductId(150)
                    .build();

            byte[] data = requestToSerialize.toByteArray();

            System.out.print("Hex bytes: ");
            for (byte value : data) {
                System.out.printf("%02X ", value & 0xFF);
            }
            System.out.println();

            ProductRequest decodedRequest = ProductRequest.parseFrom(data);
            System.out.println("Decoded product ID: " + decodedRequest.getProductId());

            if (decodedRequest.getProductId() != 150) {
                throw new IllegalStateException("Expected decoded product ID 150");
            }
        } finally {
            // TODO: Shut down the channel in a finally block.
            channel.shutdown();
            if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                channel.shutdownNow();
            }
        }
    }

    private static void printProduct(Product product) {
        System.out.printf(
                "%d | %s | %s | %.2f | available=%b | %s | rating=%.1f%n",
                product.getProductId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getAvailable(),
                product.getCategory(),
                product.getRating()
        );
    }
}