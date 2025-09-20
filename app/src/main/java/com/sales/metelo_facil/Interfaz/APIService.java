package com.sales.metelo_facil.Interfaz;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface APIService {

    @Multipart
    @POST("Archivos")
    Call<ResponseBody> uploadMultiFile(
            @Part MultipartBody.Part[] files,
            @Part("description") RequestBody id_ProductoNuevo
    );
}
