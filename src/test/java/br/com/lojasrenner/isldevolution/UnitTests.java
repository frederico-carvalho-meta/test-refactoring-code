package br.com.lojasrenner.isldevolution;

import br.com.lojasrenner.isldevolution.service.DissolutionFlowServiceTest;
import br.com.lojasrenner.isldevolution.service.StoreCreditServiceTest;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import br.com.lojasrenner.isldevolution.service.FindDevolutionOrderDetailByCodeServiceTest;

@RunWith(Suite.class)
@Suite.SuiteClasses(value = {
        FindDevolutionOrderDetailByCodeServiceTest.class,
        DissolutionFlowServiceTest.class,
        StoreCreditServiceTest.class
})
public class UnitTests {
}
