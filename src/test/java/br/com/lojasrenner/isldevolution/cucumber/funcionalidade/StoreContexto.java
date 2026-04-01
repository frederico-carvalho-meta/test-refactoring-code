package br.com.lojasrenner.isldevolution.cucumber.funcionalidade;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import br.com.lojasrenner.isldevolution.cucumber.datatable.StoreDataTable;
import br.com.lojasrenner.isldevolution.entity.Store;
import br.com.lojasrenner.isldevolution.repository.StoreRepositoryTestHelper;

@Component
public class StoreContexto {

    @Autowired
    private StoreRepositoryTestHelper storeRepository;

    public void cadastrar(List<StoreDataTable> storeDataTableList) {
        storeDataTableList.forEach(storeDataTable -> {
            Store store = gerarStore(storeDataTable);
            storeRepository.save(store);
        });
    }

    private Store gerarStore(StoreDataTable storeDataTable) {
        return Store.builder()
                .id(storeDataTable.getId())
                .company(storeDataTable.getCompany())
                .code(storeDataTable.getCode())
                .name(storeDataTable.getName())
                .active(storeDataTable.isActive())
                .limitOrderWave(storeDataTable.getLimitOrderWave())
                .limitItemWave(storeDataTable.getLimitItemWave())
                .address(storeDataTable.getAddress())
                .stateName(storeDataTable.getStateName())
                .countryName(storeDataTable.getCountryName())
                .postalCode(storeDataTable.getPostalCode())
                .cityName(storeDataTable.getCityName())
                .build();
    }
}