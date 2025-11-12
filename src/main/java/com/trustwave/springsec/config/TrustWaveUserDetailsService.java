package com.trustwave.springsec.config;

import com.trustwave.springsec.entity.Customer;
import com.trustwave.springsec.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TrustWaveUserDetailsService implements UserDetailsService {

  private final CustomerRepository customerRepository;

  /**
   * Loads the user details by username (email in this case).
   * @param username the username identifying the user whose data is required.
   */
  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    Customer customer = customerRepository.findByEmail(username).orElseThrow(() ->
            new UsernameNotFoundException("User not found with email: " + username));
    List<GrantedAuthority> grantedAuthorities = List.of(new SimpleGrantedAuthority(customer.getRole()));
    return new User(customer.getEmail(), customer.getPwd(), grantedAuthorities);
  }
}
