from django.contrib import admin
from .models import Venue, VenueImage

class VenueImageInline(admin.TabularInline):
    model = VenueImage
    extra = 1

@admin.register(Venue)
class VenueAdmin(admin.ModelAdmin):
    list_display = ['name_en', 'name_ar', 'price', 'capacity', 'is_active', 'is_featured', 'created_at']
    list_filter = ['is_active', 'is_featured', 'created_at']
    search_fields = ['name_ar', 'name_en', 'address_ar', 'address_en']
    readonly_fields = ['created_at', 'updated_at']
    inlines = [VenueImageInline]
    
    fieldsets = (
        ('المعلومات الأساسية', {
            'fields': ('name_ar', 'name_en', 'description_ar', 'description_en')
        }),
        ('الموقع والعنوان', {
            'fields': ('address_ar', 'address_en', 'latitude', 'longitude')
        }),
        ('الأسعار والمعلومات', {
            'fields': ('price', 'capacity', 'phone', 'email', 'website')
        }),
        ('الميزات والحالة', {
            'fields': ('features', 'is_active', 'is_featured')
        }),
    )

@admin.register(VenueImage)
class VenueImageAdmin(admin.ModelAdmin):
    list_display = ['venue', 'caption_en', 'display_order']
    list_filter = ['venue']
    ordering = ['venue', 'display_order']