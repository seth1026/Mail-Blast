package com.mailblast.module.recipient;

import com.mailblast.common.exception.BusinessException;
import com.mailblast.module.auth.model.User;
import com.mailblast.module.recipient.dto.CreateRecipientListRequest;
import com.mailblast.module.recipient.dto.CreateRecipientRequest;
import com.mailblast.module.recipient.dto.RecipientDto;
import com.mailblast.module.recipient.dto.RecipientListDto;
import com.mailblast.module.recipient.model.Recipient;
import com.mailblast.module.recipient.model.RecipientList;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecipientService {

    private final RecipientRepository recipientRepository;
    private final RecipientListRepository listRepository;

    @Transactional(readOnly = true)
    public List<RecipientListDto> getLists(User user) {
        return listRepository.findByOrganizationId(user.getOrganization().getId())
                .stream()
                .map(this::mapToListDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public RecipientListDto createList(CreateRecipientListRequest request, User user) {
        RecipientList list = RecipientList.builder()
                .organization(user.getOrganization())
                .name(request.getName())
                .build();
        return mapToListDto(listRepository.save(list));
    }

    @Transactional
    public RecipientListDto updateList(UUID listId, com.mailblast.module.recipient.dto.UpdateRecipientListRequest request, User user) {
        RecipientList list = listRepository.findByIdAndOrganizationId(listId, user.getOrganization().getId())
                .orElseThrow(() -> new BusinessException("List not found"));
        list.setName(request.getName());
        return mapToListDto(listRepository.save(list));
    }

    @Transactional
    public void deleteList(UUID listId, User user) {
        RecipientList list = listRepository.findByIdAndOrganizationId(listId, user.getOrganization().getId())
                .orElseThrow(() -> new BusinessException("List not found"));
        // Unlink recipients from this list instead of deleting them, so they stay in the org's global pool
        // and we avoid foreign key violations with campaign_recipients
        recipientRepository.unlinkRecipientsFromList(user.getOrganization().getId(), listId);
        listRepository.delete(list);
    }

    @Transactional(readOnly = true)
    public Page<RecipientDto> getRecipients(User user, Pageable pageable) {
        return recipientRepository.findByOrganizationId(user.getOrganization().getId(), pageable)
                .map(this::mapToRecipientDto);
    }

    @Transactional(readOnly = true)
    public Page<RecipientDto> getRecipientsByList(UUID listId, User user, Pageable pageable) {
        return recipientRepository.findByOrganizationIdAndListId(user.getOrganization().getId(), listId, pageable)
                .map(this::mapToRecipientDto);
    }

    @Transactional
    public RecipientDto createRecipient(CreateRecipientRequest request, User user) {
        if (recipientRepository.existsByOrganizationIdAndEmail(user.getOrganization().getId(), request.getEmail())) {
            throw new BusinessException("Recipient with this email already exists in your organization.");
        }

        RecipientList list = null;
        if (request.getListId() != null) {
            list = listRepository.findByIdAndOrganizationId(request.getListId(), user.getOrganization().getId())
                    .orElseThrow(() -> new BusinessException("List not found"));
        }

        Recipient recipient = Recipient.builder()
                .organization(user.getOrganization())
                .list(list)
                .email(request.getEmail())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .company(request.getCompany())
                .role(request.getRole())
                .jobDescription(request.getJobDescription())
                .techStack(request.getTechStack())
                .customFields(request.getCustomFields())
                .build();

        recipient = recipientRepository.save(recipient);

        if (list != null) {
            list.setTotalCount(list.getTotalCount() + 1);
            listRepository.save(list);
        }

        return mapToRecipientDto(recipient);
    }

    @Transactional
    public RecipientDto updateRecipient(UUID id, CreateRecipientRequest request, User user) {
        Recipient recipient = recipientRepository.findByIdAndOrganizationId(id, user.getOrganization().getId())
                .orElseThrow(() -> new BusinessException("Recipient not found"));

        if (!recipient.getEmail().equals(request.getEmail()) && 
            recipientRepository.existsByOrganizationIdAndEmail(user.getOrganization().getId(), request.getEmail())) {
            throw new BusinessException("Recipient with this email already exists in your organization.");
        }

        recipient.setEmail(request.getEmail());
        recipient.setFirstName(request.getFirstName());
        recipient.setLastName(request.getLastName());
        recipient.setCompany(request.getCompany());
        recipient.setRole(request.getRole());
        recipient.setJobDescription(request.getJobDescription());
        recipient.setTechStack(request.getTechStack());
        recipient.setCustomFields(request.getCustomFields());

        return mapToRecipientDto(recipientRepository.save(recipient));
    }

    @Transactional
    public void deleteRecipient(UUID id, User user) {
        Recipient recipient = recipientRepository.findByIdAndOrganizationId(id, user.getOrganization().getId())
                .orElseThrow(() -> new BusinessException("Recipient not found"));

        if (recipient.getList() != null) {
            RecipientList list = recipient.getList();
            list.setTotalCount(Math.max(0, list.getTotalCount() - 1));
            listRepository.save(list);
        }

        recipientRepository.delete(recipient);
    }

    private RecipientListDto mapToListDto(RecipientList list) {
        return RecipientListDto.builder()
                .id(list.getId())
                .name(list.getName())
                .totalCount(list.getTotalCount())
                .createdAt(list.getCreatedAt())
                .build();
    }

    private RecipientDto mapToRecipientDto(Recipient recipient) {
        return RecipientDto.builder()
                .id(recipient.getId())
                .listId(recipient.getList() != null ? recipient.getList().getId() : null)
                .email(recipient.getEmail())
                .firstName(recipient.getFirstName())
                .lastName(recipient.getLastName())
                .company(recipient.getCompany())
                .role(recipient.getRole())
                .jobDescription(recipient.getJobDescription())
                .techStack(recipient.getTechStack())
                .customFields(recipient.getCustomFields())
                .createdAt(recipient.getCreatedAt())
                .build();
    }
}
