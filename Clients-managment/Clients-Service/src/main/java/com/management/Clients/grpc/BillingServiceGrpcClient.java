package com.management.Clients.grpc;

import org.hibernate.engine.spi.Managed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import billing.BillingResponse;
import billing.BillingServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

@Service
public class BillingServiceGrpcClient {

    private static final Logger log = LoggerFactory.getLogger(BillingServiceGrpcClient.class);

    private final BillingServiceGrpc.BillingServiceBlockingStub BlockingStub;

    public BillingServiceGrpcClient(
        @Value("${billing.service.grpc.address:localhost}") String ServiceAddress,
        @Value("${billing.service.grpc.port:4001}") int ServicePort
    ) {
        log.info("Connecting to BillingServiceGrpcClient with address: {} and port: {}", ServiceAddress, ServicePort);

        ManagedChannel channel = ManagedChannelBuilder.forAddress(ServiceAddress, ServicePort)
                .usePlaintext()
                .build();

        BlockingStub = BillingServiceGrpc.newBlockingStub(channel);
    }

    public BillingResponse createBillingAccount(String customerId, String name, String email) {
        log.info("Creating billing account via gRPC client");

        // Build the request object to send to the BillingService
        billing.BillingRequest request = billing.BillingRequest.newBuilder()
                .setCustomerId(customerId)
                .setName(name)
                .setEmail(email)
                .build();

        // Call the gRPC service and get the response
        BillingResponse response = BlockingStub.createBillingAccount(request);

        log.info("Received response from BillingService: {}", response);

        return response;
    }

}
