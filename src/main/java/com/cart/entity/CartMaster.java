package com.cart.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cart_master")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartId;

    private String customerId;

    private String customerName;

    private Double totalAmount;

    private Integer totalItems;

    private LocalDateTime createdAt;

    @OneToMany(
            mappedBy = "cartMaster",

            cascade = CascadeType.ALL,

            fetch = FetchType.LAZY
    )

    @JsonManagedReference

    @Builder.Default
    private List<CartItem> cartItems = new ArrayList<>();
}
