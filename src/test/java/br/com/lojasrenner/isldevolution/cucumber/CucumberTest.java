package br.com.lojasrenner.isldevolution.cucumber;

import org.junit.runner.RunWith;

import cucumber.api.CucumberOptions;
import cucumber.api.junit.Cucumber;

@RunWith(Cucumber.class)
@CucumberOptions(plugin = "pretty", features = "src/test/features", format = {"json:target/cucumber.json"})
public class CucumberTest {

}