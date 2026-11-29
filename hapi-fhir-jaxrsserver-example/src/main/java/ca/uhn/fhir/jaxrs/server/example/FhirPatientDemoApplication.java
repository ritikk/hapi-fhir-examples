package ca.uhn.fhir.jaxrs.server.example;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Fhir Patient Demo Application
 * 
 * @author Peter Van Houte | peter.vanhoute@agfa.com | Agfa Healthcare
 */
@ApplicationPath(value=FhirPatientDemoApplication.PATH)
public class FhirPatientDemoApplication extends Application {
    /** The demo application path */
    public final static String PATH = "/jaxrs-demo";
}
