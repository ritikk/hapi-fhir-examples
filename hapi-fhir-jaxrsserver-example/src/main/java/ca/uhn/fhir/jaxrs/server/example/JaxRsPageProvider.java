package ca.uhn.fhir.jaxrs.server.example;

import jakarta.ejb.Stateless;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import ca.uhn.fhir.jaxrs.server.AbstractJaxRsPageProvider;
import ca.uhn.fhir.rest.api.Constants;
import ca.uhn.fhir.rest.server.IPagingProvider;

@Path("/")
@Stateless
@Produces({ MediaType.APPLICATION_JSON, Constants.CT_FHIR_JSON, Constants.CT_FHIR_XML })
public class JaxRsPageProvider extends AbstractJaxRsPageProvider {

	@Override
	public IPagingProvider getPagingProvider() {
		return JaxRsPatientRestProvider.PAGE_PROVIDER;
	}

}
