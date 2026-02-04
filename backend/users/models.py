from django.db import models
from django.contrib.auth.models import AbstractUser
from django.utils.translation import gettext_lazy as _

class Venue(models.Model):
    name_ar = models.CharField(_("Arabic Name"), max_length=200)
    name_en = models.CharField(_("English Name"), max_length=200)

    
class User(AbstractUser):
    USER_TYPE_CHOICES = (
        ('venue_owner', 'مالك قاعة'),
        ('customer', 'عميل'),
        ('admin', 'مدير النظام'),
    )
    
    user_type = models.CharField(max_length=20, choices=USER_TYPE_CHOICES, default='customer')
    phone = models.CharField(max_length=20, blank=True)
    profile_image = models.URLField(blank=True)
    is_verified = models.BooleanField(default=False)
    
    def __str__(self):
        return f"{self.username} - {self.get_user_type_display()}"

class VenueOwnerProfile(models.Model):
    user = models.OneToOneField(User, on_delete=models.CASCADE, related_name='venue_owner_profile')
    venue_name = models.CharField(max_length=200)
    description = models.TextField(blank=True)
    commercial_register = models.CharField(max_length=100, blank=True)
    tax_number = models.CharField(max_length=100, blank=True)
    
    def __str__(self):
        return self.venue_name