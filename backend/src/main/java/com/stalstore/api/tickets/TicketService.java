package com.stalstore.api.tickets;

import com.stalstore.api.users.UserEntity;
import com.stalstore.api.users.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@Transactional(readOnly = true)
public class TicketService {
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketDtoMapper ticketDtoMapper;

    public TicketService(TicketRepository ticketRepository,
                         UserRepository userRepository,
                         TicketDtoMapper ticketDtoMapper) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.ticketDtoMapper = ticketDtoMapper;
    }

    @Transactional
    public TicketDto create(long authorId, String type, String description, Long targetUserId, Long lotId, Long messageId) {
        UserEntity author = userRepository.findById(authorId).orElseThrow();
        TicketEntity t = new TicketEntity();
        t.setAuthor(author);
        t.setType(type);
        t.setDescription(description);
        t.setTargetUserId(targetUserId);
        t.setLotId(lotId);
        t.setMessageId(messageId);
        return ticketDtoMapper.toDto(ticketRepository.save(t));
    }

    public Page<TicketDto> list(String status, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0,page), Math.min(Math.max(1,size),100));
        Page<TicketEntity> data = (status == null || status.isBlank())
                ? ticketRepository.findAll(pageable)
                : ticketRepository.findByStatus(status, pageable);
        return data.map(ticketDtoMapper::toDto);
    }

    public TicketDto get(long id) {
        return ticketDtoMapper.toDto(ticketRepository.findById(id).orElse(null));
    }

    @Transactional
    public TicketDto setStatus(long id, String status) {
        TicketEntity t = ticketRepository.findById(id).orElseThrow();
        t.setStatus(status);
        t.setUpdatedAt(OffsetDateTime.now());
        return ticketDtoMapper.toDto(ticketRepository.save(t));
    }
}








