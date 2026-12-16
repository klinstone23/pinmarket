package com.pinmarket.controller;
import com.pinmarket.dto.ApiDtos.UploadDto;import com.pinmarket.service.ImageService;import java.io.InputStream;import org.springframework.core.io.InputStreamResource;import org.springframework.http.*;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;import org.springframework.web.multipart.MultipartFile;
@RestController @RequestMapping("/api/uploads") public class UploadController {
 private final ImageService images;public UploadController(ImageService i){images=i;}
 @PostMapping @PreAuthorize("hasAnyRole('SELLER','ADMIN','SUPER_ADMIN')") public UploadDto upload(Authentication a,@RequestParam("image") MultipartFile image){return images.upload(a.getName(),image);}
 @GetMapping("/{id}") public ResponseEntity<InputStreamResource> get(@PathVariable String id){var image=images.get(id);InputStream stream=images.read(id);return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.getContentType())).cacheControl(CacheControl.maxAge(java.time.Duration.ofHours(1)).cachePublic()).body(new InputStreamResource(stream));}
 @DeleteMapping("/{id}") @PreAuthorize("hasAnyRole('SELLER','ADMIN','SUPER_ADMIN')") public void delete(Authentication a,@PathVariable String id){boolean admin=a.getAuthorities().stream().anyMatch(x->(x.getAuthority().equals("ROLE_ADMIN")||x.getAuthority().equals("ROLE_SUPER_ADMIN")));images.delete(a.getName(),id,admin);}
}
