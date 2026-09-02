package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.mapper.CountryMapper;
import archmap.com.architecturemap.pojo.Country;
import archmap.com.architecturemap.service.CountryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CountryServiceImpl implements CountryService {
    @Autowired
    private CountryMapper countryMapper;

    @Override
    public List<Country> searchAll() {
        return countryMapper.searchAll();
    }
}
