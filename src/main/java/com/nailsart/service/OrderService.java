package com.nailsart.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.nailsart.dto.order.OrderHistoryResponseDTO;
import com.nailsart.dto.order.OrderRequestDTO;
import com.nailsart.dto.order.OrderResponseDTO;
import com.nailsart.entity.Order;
import com.nailsart.entity.OrderDetails;
import com.nailsart.entity.Product;
import com.nailsart.entity.User;
import com.nailsart.repository.OrderRepository;
import com.nailsart.repository.ProductRepository;
import com.nailsart.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;


    public OrderResponseDTO makeOrder(OrderRequestDTO request, Integer userId) {
    User user = userRepository.findById(Long.valueOf(userId))
            .orElseThrow(() -> new RuntimeException("User not found"));

    Order order = new Order();
    order.setUser(user);
    order.setOrderDate(LocalDate.now());

    List<OrderDetails> details = new ArrayList<>();
    double total = 0;

    for(OrderRequestDTO.OrderItemDTO item:request.getItems()){

    Product product = productRepository.findById(item.getProductId())
	.orElseThrow(()-> new RuntimeException("Producto no encontrado"));
    

    if(product.getStock() < item.getQuantity()){
     throw new RuntimeException("Insufficient stock for the product: " + product.getProduct_name());
}

    product.setStock(product.getStock() - item.getQuantity());
    productRepository.save(product);

    OrderDetails detail = new OrderDetails();
    detail.setOrder(order);
    detail.setProduct(product);
    detail.setQuantity(item.getQuantity());

    details.add(detail);

    total += product.getPrice() * item.getQuantity();
}

    order.setDetails(details);
    order.setTotal(total);
    Order savedOrder = orderRepository.save(order);

    OrderResponseDTO response = new OrderResponseDTO();
    response.setOrderId(savedOrder.getOrderId());
    response.setUsername(user.getUsername());
    response.setOrderDate(savedOrder.getOrderDate());
    response.setTotal(savedOrder.getTotal());
    response.setMessage("Thank you for your purchase!");

    List<OrderResponseDTO.OrderItemResponseDTO> itemResponse = new ArrayList<>();
    for(OrderDetails detail: details){
        OrderResponseDTO.OrderItemResponseDTO itemDTO = new OrderResponseDTO.OrderItemResponseDTO();
        itemDTO.setProductName(detail.getProduct().getProduct_name());
        itemDTO.setQuantity(detail.getQuantity());
        itemDTO.setPrice(detail.getProduct().getPrice());
        itemResponse.add(itemDTO);
    }

    response.setItems(itemResponse);
    return response;
}

    public List<OrderHistoryResponseDTO> getOrderHistory(Integer userId) {
    List<Order> orders = orderRepository.findByUserId(Long.valueOf(userId));
    List<OrderHistoryResponseDTO> listOrders = new ArrayList<>();

    for(Order o: orders){
        OrderHistoryResponseDTO response = new OrderHistoryResponseDTO();
        response.setOrderId(o.getOrderId());
        response.setOrderDate(o.getOrderDate());
        response.setTotal(o.getTotal());

        List<OrderHistoryResponseDTO.OrderItemDTO> itemsResponse = new ArrayList<>();

        for(OrderDetails detail: o.getDetails()){
            OrderHistoryResponseDTO.OrderItemDTO itemDTO = new OrderHistoryResponseDTO.OrderItemDTO();
            itemDTO.setProductName(detail.getProduct().getProduct_name());
            itemDTO.setQuantity(detail.getQuantity());
            itemDTO.setPrice(detail.getProduct().getPrice());
            itemsResponse.add(itemDTO);
        }

        response.setItems(itemsResponse);
        listOrders.add(response);
    }

    return listOrders;
}

}