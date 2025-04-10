package test.wopi.demo.service;

import org.springframework.stereotype.Service;

@Service
public class AccessTokenServiceImpl implements AccessTokenService {
    @Override
    public boolean isValid(String fileId, String token) {
        if(!"MyAccessToken".equals(token)){
            return false;
        }
        return true;
    }
}
