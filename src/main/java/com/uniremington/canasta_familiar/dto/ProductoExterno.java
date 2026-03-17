package com.uniremington.canasta_familiar.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductoExterno {

    @JsonProperty("product_name")
    private String productName;

    @JsonProperty("brands")
    private String brands;

    @JsonProperty("image_url")
    private String imageUrl;

    // Constructor vacío
    public ProductoExterno() {
    }

    // Getters y Setters
    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getBrands() {
        return brands;
    }

    public void setBrands(String brands) {
        this.brands = brands;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    // Método para nombre completo
    public String getNombreCompleto() {
        if (brands != null && !brands.isEmpty()) {
            return productName + " - " + brands;
        }
        return productName;
    }
}