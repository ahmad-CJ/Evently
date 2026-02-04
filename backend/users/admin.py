from django.contrib import admin
from django.contrib.auth.admin import UserAdmin
from .models import User, VenueOwnerProfile

@admin.register(User)
class CustomUserAdmin(UserAdmin):
    list_display = ['username', 'email', 'user_type', 'is_verified', 'is_staff']
    list_filter = ['user_type', 'is_verified', 'is_staff']
    fieldsets = UserAdmin.fieldsets + (
        ('معلومات إضافية', {
            'fields': ('user_type', 'phone', 'profile_image', 'is_verified')
        }),
    )

@admin.register(VenueOwnerProfile)
class VenueOwnerProfileAdmin(admin.ModelAdmin):
    list_display = ['user', 'venue_name', 'commercial_register']
    search_fields = ['venue_name', 'user__username']