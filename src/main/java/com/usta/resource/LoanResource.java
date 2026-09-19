package com.usta.resource;

import java.util.List;

import com.usta.dto.LoanDTO;
import com.usta.model.Loan;
import com.usta.service.LoanService;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/loans")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LoanResource {

    @Inject
    LoanService service;

    // Lista todos
    @GET
    public List<Loan> list() {
        return service.findAll();
    }

    // Busca por id
    @GET
    @Path("/{id}")
    public Loan get(@PathParam("id") Long id) {
        return service.findById(id);
    }

    // Crea / Presta un equipo (JSON validado)
    @POST
    public Response create(@Valid LoanDTO dto) {
        Loan created = service.create(dto);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    // Devolver equipo prestado
    @PUT
    @Path("/{id}/return")
    public Loan returnLoan(@PathParam("id") Long id) {
        return service.returnLoan(id);
    }

    // Elimina por id
    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        service.delete(id);
        return Response.noContent().build();
    }
}
