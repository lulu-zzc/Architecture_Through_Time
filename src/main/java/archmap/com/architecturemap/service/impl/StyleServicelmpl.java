package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.mapper.StyleMapper;
import archmap.com.architecturemap.pojo.Style;
import archmap.com.architecturemap.service.StyleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StyleServicelmpl implements StyleService {
    @Autowired
    private StyleMapper styleMapper;

    @Override
    public List<Style> searchAll() {
        return styleMapper.searchAll();
    }
}
