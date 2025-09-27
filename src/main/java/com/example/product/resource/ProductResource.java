package com.example.product.resource;

import com.example.product.model.Product;
import com.example.product.service.ProductService;
import com.example.product.dto.ErrorResponse;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.net.URI;
import java.util.*;

@Path("/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {

    @Inject
    ProductService service;

    @POST
    public Uni<Response> create(@Valid Product product, @Context UriInfo uriInfo) {
        return service.create(product)
                .map(created -> {
                    URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.getId())).build();
                    return Response.created(uri).entity(created).build();
                });
    }

    @GET
    public Multi<Product> listAll() {
        return service.listAll();
    }

    @GET
    @Path("/sorted-by-price")
    public Uni<List<Product>> listSortedByPrice() {
        return service.findAllSortedByPriceAsc();
    }

    @GET
    @Path("/{id}")
    public Uni<Response> getById(@PathParam("id") Integer id) {
        return service.findById(id)
                .map(p -> p == null
                        ? Response.status(Response.Status.NOT_FOUND).entity(new ErrorResponse("Product not found")).build()
                        : Response.ok(p).build());
    }

    @PUT
    @Path("/{id}")
    public Uni<Response> update(@PathParam("id") Integer id, @Valid Product product) {
        return service.update(id, product)
                .map(updated -> updated == null
                        ? Response.status(Response.Status.NOT_FOUND).entity(new ErrorResponse("Product not found")).build()
                        : Response.ok(updated).build());
    }

    @DELETE
    @Path("/{id}")
    public Uni<Response> delete(@PathParam("id") Integer id) {
        return service.delete(id)
                .map(deleted -> deleted
                        ? Response.noContent().build()
                        : Response.status(Response.Status.NOT_FOUND).entity(new ErrorResponse("Product not found")).build());
    }

    @GET
    @Path("/{id}/stock")
    public Uni<Response> checkStock(@PathParam("id") Integer id, @QueryParam("count") @DefaultValue("1") int count) {
        if (count < 0) {
            return Uni.createFrom().item(Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("count must be >= 0")).build());
        }
        return service.findById(id)
                .map(p -> {
                    if (p == null) return Response.status(Response.Status.NOT_FOUND).entity(new ErrorResponse("Product not found")).build();
                    boolean ok = p.getQuantity() >= count;
                    return Response.ok(Collections.singletonMap("available", ok)).build();
                });
    }
}
