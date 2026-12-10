package mx.taller.cuentas_api.exception.mapper;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import mx.taller.cuentas_api.dto.ErrorDto;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.ReglaDeNegocioException;

/** Un dato inválido es 400; cualquier otra regla de negocio violada es 409. */
@Provider
public class ReglaNegocioExceptionMapper implements ExceptionMapper<ReglaDeNegocioException> {

    @Override
    public Response toResponse(ReglaDeNegocioException ex) {
        Response.Status status = ex instanceof DatoInvalidoException
                ? Response.Status.BAD_REQUEST
                : Response.Status.CONFLICT;
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorDto(ErrorDto.codigoDe(ex), ex.getMessage()))
                .build();
    }
}