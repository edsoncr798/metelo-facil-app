package com.sales.metelo_facil.Interfaz;

import com.sales.metelo_facil.Modelos.DetalleOrdenCompra;
import com.sales.metelo_facil.Modelos.Usuario;
import com.sales.metelo_facil.Modelos.ordenCompraNuevo;
import com.sales.metelo_facil.Modelos.ordenCompraPendiente;
import com.sales.metelo_facil.Modelos.ordenCompraSinProcesar;
import com.sales.metelo_facil.Modelos.ordenCompraTerminado;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface APIService {

    @Multipart
    @POST("Archivos")
    Call<ResponseBody> uploadMultiFile(
            @Part MultipartBody.Part[] files,
            @Part("description") RequestBody id_ProductoNuevo
    );

    // 1. Usuarios
    @POST("api/usuarios/nuevo")
    Call<Map<String, Object>> crearUsuario(@Body Map<String, String> usuario);

    @POST("api/usuarios/validar")
    Call<Usuario> validarUsuario(@Body Map<String, String> credenciales);

    // 2. Detalle de Orden de Compra
    @GET("api/detalle-orden")
    Call<List<DetalleOrdenCompra>> obtenerDetalleOrden(
            @Query("numeroOrden") String numeroOrden,
            @Query("numeroAlmacen") String numeroAlmacen
    );

    @GET("api/detalle-guardado/{idControlAlmacen}")
    Call<List<DetalleOrdenCompra>> obtenerDetalleGuardado(
            @Path("idControlAlmacen") int idControlAlmacen
    );

    // 3. Control de Almacén
    @POST("api/control-almacen/guardar")
    Call<ordenCompraNuevo> guardarControl(@Body Map<String, Object> body);

    @POST("api/control-almacen/actualizar-item")
    Call<Map<String, String>> actualizarItem(@Body Map<String, Object> body);

    @POST("api/control-almacen/finalizar")
    Call<Map<String, String>> finalizarControl(@Body Map<String, Object> body);

    @GET("api/control-almacen/terminados")
    Call<List<ordenCompraTerminado>> listarTerminados(
            @Query("almacen") String almacen,
            @Query("fecha") String fecha
    );

    @GET("api/control-almacen/pendientes")
    Call<List<ordenCompraPendiente>> listarPendientes(
            @Query("almacen") String almacen
    );

    @GET("api/control-almacen/sin-procesar")
    Call<List<ordenCompraSinProcesar>> listarSinProcesar(
            @Query("almacen") String almacen
    );
}
