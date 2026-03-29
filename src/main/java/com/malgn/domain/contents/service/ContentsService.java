package com.malgn.domain.contents.service;

import com.malgn.common.exception.ForbiddenException;
import com.malgn.common.exception.ResourceNotFoundException;
import com.malgn.domain.contents.dto.ContentsRequest;
import com.malgn.domain.contents.dto.ContentsResponse;
import com.malgn.domain.contents.entity.Contents;
import com.malgn.domain.contents.repository.ContentsRepository;
import com.malgn.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ContentsService {

    private final ContentsRepository contentsRepository;

    @Transactional
    public ContentsResponse create(ContentsRequest request, String username) {
        Contents contents = Contents.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .createdBy(username)
                .build();
        return ContentsResponse.from(contentsRepository.save(contents));
    }

    @Transactional(readOnly = true)
    public Page<ContentsResponse> findAll(String keyword, String sort, int page) {
        Sort sortObj = switch (sort) {
            case "viewCount" -> Sort.by(Sort.Direction.DESC, "viewCount");
            default -> Sort.by(Sort.Direction.DESC, "createdDate");
        };

        Pageable pageable = PageRequest.of(page, 10, sortObj);

        String kw = StringUtils.hasText(keyword) ? keyword : null;
        return contentsRepository.findByKeyword(kw, pageable).map(ContentsResponse::from);
    }

    @Transactional
    public ContentsResponse findById(Long id) {
        contentsRepository.incrementViewCount(id);
        Contents contents = getOrThrow(id);
        return ContentsResponse.from(contents);
    }

    @Transactional
    public ContentsResponse update(Long id, ContentsRequest request, Authentication auth) {
        Contents contents = getOrThrow(id);
        checkUser(contents, auth);
        contents.update(request.getTitle(), request.getDescription(), auth.getName());
        return ContentsResponse.from(contents);
    }

    @Transactional
    public void delete(Long id, Authentication auth) {
        Contents contents = getOrThrow(id);
        checkUser(contents, auth);
        contentsRepository.delete(contents);
    }

    private Contents getOrThrow(Long id) {
        return contentsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("콘텐츠를 찾을 수 없습니다. id: " + id));
    }

    private void checkUser(Contents contents, Authentication auth) {
        boolean isAdmin = auth.getAuthorities()
                .contains(new SimpleGrantedAuthority(User.Role.ADMIN.name()));
        boolean isOwner = contents.getCreatedBy().equals(auth.getName());

        if (!isAdmin && !isOwner) {
            throw new ForbiddenException("해당 콘텐츠에 대한 권한이 없습니다.");
        }
    }
}
