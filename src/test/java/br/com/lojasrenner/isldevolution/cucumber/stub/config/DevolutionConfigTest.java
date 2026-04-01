package br.com.lojasrenner.isldevolution.cucumber.stub.config;

import br.com.lojasrenner.isldevolution.facade.*;
import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import br.com.lojasrenner.isldevolution.cucumber.stub.OMSAdapterClientStub;
import br.com.lojasrenner.isldevolution.cucumber.stub.RetireNaLojaClientStub;

import static org.mockito.Mockito.mock;

@Configuration
public class DevolutionConfigTest {

	@Bean
	@Primary
	public OMSAdapterClient omsAdapterClient() {
		return new OMSAdapterClientStub();
	}

	@Bean
	@Primary
	public RetireNaLojaClient retireNaLojaClient() {
		return new RetireNaLojaClientStub();
	}

	@Bean
	@Primary
	public StoreCreditClient storeCreditClient() {
		return mock(StoreCreditClient.class);
	}

	@Bean
	@Primary
	public RmaClient rmaClient() {
		return mock(RmaClient.class);
	}

	@Bean
	@Primary
	public AuthClient authClient() {
		return Mockito.mock(AuthClient.class);
	}

	@Bean
	@Primary
	public ReleaseNotesClient releaseNotesClient() {
		return Mockito.mock(ReleaseNotesClient.class);
	}

	@Bean
	@Primary
	public TrueVueClient trueVueClient() {
		return Mockito.mock(TrueVueClient.class);
	}
}