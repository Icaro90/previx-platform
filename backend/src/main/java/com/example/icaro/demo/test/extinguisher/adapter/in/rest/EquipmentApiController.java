package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import com.example.icaro.demo.test.extinguisher.application.dto.MvpData.EquipmentGroupView;
import com.example.icaro.demo.test.extinguisher.application.dto.MvpData.EquipmentPage;
import com.example.icaro.demo.test.extinguisher.application.dto.MvpData.EquipmentView;
import com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentStatus;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class EquipmentApiController {
    private final MvpUseCases useCases;

    public EquipmentApiController(MvpUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/equipment")
    public List<EquipmentView> equipment(@RequestParam(required = false) Long customerId,
                                         @RequestParam(required = false) EquipmentFamily family,
                                         @RequestParam(required = false) EquipmentStatus status) {
        return useCases.equipment(customerId, family, status);
    }

    @GetMapping("/equipment/page")
    public EquipmentPage equipmentPage(@RequestParam(required = false) Long customerId,
                                       @RequestParam(required = false) EquipmentFamily family,
                                       @RequestParam(required = false) EquipmentStatus status,
                                       @RequestParam(defaultValue = "") String search,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "25") int size) {
        return useCases.equipmentPage(customerId, family, status, search, page, size);
    }

    @GetMapping("/equipment/{id}")
    public EquipmentView equipment(@PathVariable long id) {
        return useCases.equipment(id);
    }

    @PostMapping("/equipment")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public EquipmentView createEquipment(@Valid @RequestBody ApiDtos.EquipmentRequest request) {
        return useCases.createEquipment(equipmentInput(request));
    }

    @PutMapping("/equipment/{id}")
    @Transactional
    public EquipmentView updateEquipment(@PathVariable long id,
                                         @Valid @RequestBody ApiDtos.EquipmentRequest request) {
        return useCases.updateEquipment(id, equipmentInput(request));
    }

    @GetMapping("/equipment-groups")
    public List<EquipmentGroupView> groups(@RequestParam long customerId) {
        return useCases.equipmentGroups(customerId);
    }

    @PostMapping("/equipment-groups")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public EquipmentGroupView createGroup(@Valid @RequestBody ApiDtos.EquipmentGroupRequest request) {
        return useCases.createEquipmentGroup(new MvpUseCases.EquipmentGroupInput(request.customerId(),
                request.name(), request.kind(), request.equipmentIds()));
    }

    @PutMapping("/equipment-groups/{id}/members")
    @Transactional
    public EquipmentGroupView replaceMembers(@PathVariable long id,
                                              @Valid @RequestBody ApiDtos.EquipmentGroupMembersRequest request) {
        return useCases.replaceEquipmentGroupMembers(id, request.equipmentIds());
    }

    private MvpUseCases.EquipmentInput equipmentInput(ApiDtos.EquipmentRequest request) {
        return new MvpUseCases.EquipmentInput(request.customerId(), request.family(), request.displayLabel(),
                request.locationDescription(), request.details());
    }
}
