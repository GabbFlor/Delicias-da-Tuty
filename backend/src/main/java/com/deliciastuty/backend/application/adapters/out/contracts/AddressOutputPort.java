package com.deliciastuty.backend.application.adapters.out.contracts;

import com.deliciastuty.backend.application.domain.objects.Address;

public interface AddressOutputPort {
    Address save (Address address);
}
