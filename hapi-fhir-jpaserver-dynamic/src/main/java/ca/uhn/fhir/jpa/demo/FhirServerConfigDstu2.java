package ca.uhn.fhir.jpa.demo;

import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import ca.uhn.fhir.rest.server.interceptor.LoggingInterceptor;
import ca.uhn.fhir.rest.server.interceptor.ResponseHighlighterInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.annotation.PropertySources;
import org.springframework.core.env.Environment;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.filter.CorsFilter;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.jpa.api.config.JpaStorageSettings;
import ca.uhn.fhir.batch2.jobs.config.Batch2JobsConfig;
import ca.uhn.fhir.jpa.api.config.ThreadPoolFactoryConfig;
import ca.uhn.fhir.jpa.batch2.JpaBatch2Config;
import ca.uhn.fhir.jpa.config.HapiJpaConfig;
import ca.uhn.fhir.jpa.config.JpaDstu2Config;
import ca.uhn.fhir.jpa.model.config.PartitionSettings;
import ca.uhn.fhir.jpa.model.config.SubscriptionSettings;
import ca.uhn.fhir.jpa.searchparam.submit.config.SearchParamSubmitterConfig;
import ca.uhn.fhir.jpa.subscription.channel.config.SubscriptionChannelConfig;
import ca.uhn.fhir.jpa.util.SubscriptionsRequireManualActivationInterceptorDstu2;


/**
 * This is the primary configuration file for the dynamic jpa server running with dstu2 version. 
 * It will load 2 property files: <br>
 *  <i>config/dstu2/immutable.properties</i> and <i>config/dstu2/app_${ENV}.properties</i> <br>
 * where <b>${ENV}</b> is an environment variable named <b>ENV</b> which should be set to one of the strings:
 * 	<i>local, dev, stg or prod</i>.
 *  
 *  By default it will be set to <i>local</i>, so <b>config/dstu2/app_local.properties</b> file will be loaded. 
 *  It expects properties to be exposed either as as environment variables or through property files. Note that environment variable take precedence over
 *  property files.
 *  <ul>
 *  	<li><b>ENV</b> - default value set to <i>"local"</i>. Can be set to <i>"local"</i>, <i>"dev"</i>, <i>"stg"</i> or <i>"prod"</i>.</li>
 *  	<li><b>DB_URL</b> - database url, can be exposed either as environment variable or in environment specific property file, e.g. app_local.properties</li>
 *  	<li><b>DATABASE_URL</b> - this url will be set by Heroku as a db url, if it's set, it'll overwrite db settings set with 
 *  		<b>DB_URL</b></li>
 *  	<li><b>HIBERNATE_CREATE</b> - if set to <b>true</b>, hibernate will drop and recreate schema, if set to <b>false</b>, 
 *  								  will validate the schema
 *  	<li><b>SCHEMA_NAME</b> - if set, schema name will be used in the database url, used only when <b>DATABASE_URL</b> is set.
 *  </ul>
 * 
 */
@Configuration
@EnableTransactionManagement() 
@PropertySources({ 
	@PropertySource("classpath:config/dstu2/immutable.properties"),
	@PropertySource("classpath:config/dstu2/app_${ENV:local}.properties") })
@Import({ JpaDstu2Config.class, HapiJpaConfig.class, JpaBatch2Config.class, Batch2JobsConfig.class,
	SubscriptionChannelConfig.class, SearchParamSubmitterConfig.class, ThreadPoolFactoryConfig.class })
public class FhirServerConfigDstu2 {

	private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(FhirServerConfigDstu2.class);
	
	@Autowired
	private Environment env;
	
	/**
	 * Configure FHIR properties around the the JPA server via this bean
	 */
	@SuppressWarnings("deprecation")
	@Bean
	public JpaStorageSettings daoConfig() {
	return FhirServerConfigCommon.getDaoConfig();
	}

	/**
	 * The following bean configures the database connection. The 'url' property value of "jdbc:derby:directory:jpaserver_derby_files;create=true" indicates that the server should save resources in a
	 * directory called "jpaserver_derby_files".
	 * 
	 * A URL to a remote database could also be placed here, along with login credentials and other properties supported by BasicDataSource.
	 */
	@Bean(destroyMethod = "close")
	public DataSource dataSource() {
		return FhirServerConfigCommon.getDataSource(env);
	}

	@Bean
	public PartitionSettings partitionSettings() {
		return FhirServerConfigCommon.getPartitionSettings();
	}

	@Bean
	public SubscriptionSettings subscriptionSettings() {
		return FhirServerConfigCommon.getSubscriptionSettings();
	}

	@Bean
	public LocalContainerEntityManagerFactoryBean entityManagerFactory(ConfigurableListableBeanFactory theBeanFactory, FhirContext theFhirContext) {
		return FhirServerConfigCommon.getEntityManagerFactory(env, dataSource(), theFhirContext, theBeanFactory, daoConfig());
	}

	/**
	 * Cross Origin Resource Sharing (CORS) support, registered by {@link WebInitializer}
	 */
	@Bean
	public CorsFilter corsFilter() {
		return FhirServerConfigCommon.getCorsFilter();
	}


	/**
	 * Do some fancy logging to create a nice access log that has details about each incoming request.
	 * @return
	 */
	public LoggingInterceptor loggingInterceptor() {
		return FhirServerConfigCommon.loggingInterceptor();
	}

	/**
	 * This interceptor adds some pretty syntax highlighting in responses when a browser is detected
	 * @return
	 */
	@Bean
	public ResponseHighlighterInterceptor responseHighlighterInterceptor() {
		return FhirServerConfigCommon.getResponseHighlighterInterceptor();
	}

	@Bean
	public SubscriptionsRequireManualActivationInterceptorDstu2 subscriptionSecurityInterceptor() {
		String stuVersion = (env.getProperty(Utils.STU_VERSION) == null)?Utils.DSTU2:env.getProperty(Utils.STU_VERSION) ;
		logger.info("-------STU_VERSION: " + stuVersion);
		SubscriptionsRequireManualActivationInterceptorDstu2 interceptor = new SubscriptionsRequireManualActivationInterceptorDstu2();
		return interceptor;
	}

	@Bean
	public JpaTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
		return FhirServerConfigCommon.getTransactionManager(entityManagerFactory);
	}

}
