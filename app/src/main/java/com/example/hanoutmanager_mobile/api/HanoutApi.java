package com.example.hanoutmanager_mobile.api;

import com.example.hanoutmanager_mobile.model.Category;
import com.example.hanoutmanager_mobile.model.Customer;
import com.example.hanoutmanager_mobile.model.DashboardData;
import com.example.hanoutmanager_mobile.model.DebtSettlement;
import com.example.hanoutmanager_mobile.model.MonthRevenue;
import com.example.hanoutmanager_mobile.model.Product;
import com.example.hanoutmanager_mobile.model.Sale;
import com.example.hanoutmanager_mobile.model.Supplier;
import com.example.hanoutmanager_mobile.model.User;
import com.example.hanoutmanager_mobile.model.request.DebtPaymentRequest;
import com.example.hanoutmanager_mobile.model.request.LoginRequest;
import com.example.hanoutmanager_mobile.model.request.SaleRequest;
import com.example.hanoutmanager_mobile.model.request.UserRequest;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Contrat de l'API HanoutManager (voir backend/src/server/Router.java).
 * Chaque méthode = un endpoint. Retrofit génère le code HTTP automatiquement.
 */
public interface HanoutApi {

    // ── AUTH ──
    @POST("api/auth/login")
    Call<ApiResponse<User>> login(@Body LoginRequest request);

    // ── DASHBOARD ──
    @GET("api/dashboard")
    Call<ApiResponse<DashboardData>> getDashboard();

    @GET("api/dashboard/mois")
    Call<ApiResponse<MonthRevenue>> getMonthRevenue(@Query("mois") int mois, @Query("annee") int annee);

    /** Clé = date "yyyy-MM-dd", valeur = chiffre d'affaires du jour (7 derniers jours). */
    @GET("api/dashboard/graphique")
    Call<ApiResponse<Map<String, Double>>> getSalesChart();

    // ── CATEGORIES ──
    @GET("api/categories")
    Call<ApiResponse<List<Category>>> getCategories();

    @POST("api/categories")
    Call<ApiResponse<Category>> createCategory(@Body Category category);

    @PUT("api/categories/{id}")
    Call<ApiResponse<Category>> updateCategory(@Path("id") int id, @Body Category category);

    @DELETE("api/categories/{id}")
    Call<ApiResponse<Object>> deleteCategory(@Path("id") int id);

    // ── PRODUITS ──
    @GET("api/produits")
    Call<ApiResponse<List<Product>>> getProducts();

    @GET("api/produits/alertes")
    Call<ApiResponse<List<Product>>> getProductsInAlert();

    @POST("api/produits")
    Call<ApiResponse<Product>> createProduct(@Body Product product);

    @PUT("api/produits/{id}")
    Call<ApiResponse<Product>> updateProduct(@Path("id") int id, @Body Product product);

    @DELETE("api/produits/{id}")
    Call<ApiResponse<Object>> deleteProduct(@Path("id") int id);

    // ── CLIENTS ──
    @GET("api/clients")
    Call<ApiResponse<List<Customer>>> getCustomers();

    @GET("api/clients/{id}")
    Call<ApiResponse<Customer>> getCustomer(@Path("id") int id);

    @GET("api/clients/{id}/reglements")
    Call<ApiResponse<List<DebtSettlement>>> getSettlements(@Path("id") int id);

    @POST("api/clients")
    Call<ApiResponse<Customer>> createCustomer(@Body Customer customer);

    @PUT("api/clients/{id}")
    Call<ApiResponse<Customer>> updateCustomer(@Path("id") int id, @Body Customer customer);

    @DELETE("api/clients/{id}")
    Call<ApiResponse<Object>> deleteCustomer(@Path("id") int id);

    @POST("api/clients/{id}/regler-dette")
    Call<ApiResponse<Object>> payDebt(@Path("id") int id, @Body DebtPaymentRequest request);

    // ── VENTES ──
    @GET("api/ventes")
    Call<ApiResponse<List<Sale>>> getSales();

    /** date au format "yyyy-MM-dd" */
    @GET("api/ventes/jour")
    Call<ApiResponse<List<Sale>>> getSalesOfDay(@Query("date") String date);

    @GET("api/ventes/client/{id}")
    Call<ApiResponse<List<Sale>>> getSalesOfCustomer(@Path("id") int customerId);

    @POST("api/ventes")
    Call<ApiResponse<Sale>> createSale(@Body SaleRequest request);

    @PUT("api/ventes/{id}/annuler")
    Call<ApiResponse<Object>> cancelSale(@Path("id") int id);

    // ── UTILISATEURS ──
    @GET("api/users")
    Call<ApiResponse<List<User>>> getUsers();

    @POST("api/users")
    Call<ApiResponse<User>> createUser(@Body UserRequest request);

    @PUT("api/users/{id}")
    Call<ApiResponse<User>> updateUser(@Path("id") int id, @Body UserRequest request);

    @DELETE("api/users/{id}")
    Call<ApiResponse<Object>> deleteUser(@Path("id") int id);

    // ── FOURNISSEURS ──
    @GET("api/fournisseurs")
    Call<ApiResponse<List<Supplier>>> getSuppliers();

    @POST("api/fournisseurs")
    Call<ApiResponse<Supplier>> createSupplier(@Body Supplier supplier);

    @PUT("api/fournisseurs/{id}")
    Call<ApiResponse<Supplier>> updateSupplier(@Path("id") int id, @Body Supplier supplier);

    @DELETE("api/fournisseurs/{id}")
    Call<ApiResponse<Object>> deleteSupplier(@Path("id") int id);
}
