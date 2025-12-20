package com.example.smartshop.data

import retrofit2.http.*

interface ProductApi {
    
    @GET("/products")
    suspend fun getProducts(): List<Product>
    
    @GET("/products/{id}")
    suspend fun getProduct(@Path("id") id: Int): Product
    
    @POST("/products")
    suspend fun createProduct(@Body product: Product): Product
    
    @PUT("/products/{id}")
    suspend fun updateProduct(@Path("id") id: Int, @Body product: Product): Product
    
    @DELETE("/products/{id}")
    suspend fun deleteProduct(@Path("id") id: Int)
}
