package com.deliciastuty.backend.application.adapters.out.contracts;

import com.deliciastuty.backend.application.domain.objects.Product;

public interface ProductOutputPort {
    Product save (Product product);
}
