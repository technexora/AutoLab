
package com.NexoraTech.Nexora.Service;
import com.NexoraTech.Nexora.Entity.CarBrand;
import com.NexoraTech.Nexora.DTO.CarBrandRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CarBrandService {

    CarBrand createBrand(
            CarBrandRequest request,
            MultipartFile logo
    );

    List<CarBrand> getAllBrands();

    CarBrand getBrandById(Long id);

    CarBrand updateBrand(
            Long id,
            CarBrandRequest request,
            MultipartFile logo
    );

    void deleteBrand(Long id);
}
