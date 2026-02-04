from django.db import models
from django.utils.translation import gettext_lazy as _
from django.utils.translation import gettext_lazy as _

# class Venue(models.Model):
#     name_ar = models.CharField(_("Arabic Name"), max_length=200)
#     name_en = models.CharField(_("English Name"), max_length=200)
#     # ... باقي الحقول

    
class Venue(models.Model):
    name_ar = models.CharField(_("اسم القاعة (عربي)"), max_length=200)
    name_en = models.CharField(_("Venue Name (English)"), max_length=200)
    description_ar = models.TextField(_("الوصف (عربي)"))
    description_en = models.TextField(_("Description (English)"))
    address_ar = models.TextField(_("العنوان (عربي)"))
    address_en = models.TextField(_("Address (English)"))
    price = models.DecimalField(_("السعر"), max_digits=10, decimal_places=2)
    capacity = models.IntegerField(_("السعة"))
    latitude = models.FloatField(_("خط العرض"), blank=True, null=True)
    longitude = models.FloatField(_("خط الطول"), blank=True, null=True)
    phone = models.CharField(_("رقم الهاتف"), max_length=20)
    email = models.EmailField(_("البريد الإلكتروني"), blank=True)
    website = models.URLField(_("الموقع الإلكتروني"), blank=True)
    
    FEATURE_CHOICES = [
        ('parking', 'موقف سيارات'),
        ('ac', 'تكييف'),
        ('decoration', 'ديكور'),
        ('catering', 'خدمات طعام'),
        ('music', 'نظام صوتي'),
        ('lights', 'إضاءة متطورة'),
        ('stage', 'منصة'),
        ('garden', 'حديقة'),
    ]
    features = models.JSONField(_("الميزات"), default=list, blank=True)
    
    owner = models.ForeignKey('users.User', on_delete=models.CASCADE, related_name='venues', default=1)
    is_approved = models.BooleanField(_("معتمدة"), default=False)
    is_active = models.BooleanField(_("نشط"), default=True)
    is_featured = models.BooleanField(_("مميز"), default=False)
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)
    
    class Meta:
        db_table = 'venues'
        verbose_name = _("قاعة")
        verbose_name_plural = _("القاعات")
        ordering = ['-created_at']
    
    def __str__(self):
        return f"{self.name_en} - {self.name_ar}"
    
    def is_available(self, date, start_time):
        """تحقق إذا القاعة متاحة في التاريخ والوقت المحدد"""
        conflicting_bookings = self.bookings.filter(
            event_date=date,
            status__in=['confirmed', 'pending']
        ).filter(event_time=start_time)
        return not conflicting_bookings.exists()

class VenueImage(models.Model):
    venue = models.ForeignKey(Venue, related_name='images', on_delete=models.CASCADE)
    image_url = models.URLField(_("رابط الصورة"))
    caption_ar = models.CharField(_("وصف الصورة (عربي)"), max_length=200, blank=True)
    caption_en = models.CharField(_("Image Caption (English)"), max_length=200, blank=True)
    display_order = models.IntegerField(_("ترتيب العرض"), default=0)
    
    class Meta:
        db_table = 'venue_images'
        verbose_name = _("صالة القاعة")
        verbose_name_plural = _("صور القاعات")
        ordering = ['display_order']

class AvailableSlot(models.Model):
    venue = models.ForeignKey(Venue, on_delete=models.CASCADE, related_name='available_slots')
    date = models.DateField()
    start_time = models.TimeField()
    end_time = models.TimeField()
    is_available = models.BooleanField(default=True)
    price = models.DecimalField(max_digits=10, decimal_places=2, blank=True, null=True)
    
    class Meta:
        db_table = 'available_slots'
        verbose_name = _('موعد متاح')
        verbose_name_plural = _('المواعيد المتاحة')
        unique_together = ['venue', 'date', 'start_time']
    
    def __str__(self):
        return f"{self.venue.name_ar} - {self.date} {self.start_time}"


class VenueImage(models.Model):
    IMAGE_TYPES = (
        ('image', 'صورة'),
        ('video', 'فيديو'),
        ('youtube', 'يوتيوب'),
    )
    
    venue = models.ForeignKey(Venue, related_name='media', on_delete=models.CASCADE)
    file_type = models.CharField(max_length=10, choices=IMAGE_TYPES, default='image')
    file_url = models.URLField(_("رابط الملف"))
    thumbnail_url = models.URLField(_("رابط الصورة المصغرة"), blank=True)
    caption_ar = models.CharField(_("وصف الملف (عربي)"), max_length=200, blank=True)
    caption_en = models.CharField(_("File Caption (English)"), max_length=200, blank=True)
    display_order = models.IntegerField(_("ترتيب العرض"), default=0)
    duration = models.IntegerField(_("مدة الفيديو (ثانية)"), blank=True, null=True)  # للفيديوهات فقط
    
    class Meta:
        db_table = 'venue_media'
        verbose_name = _('ملف القاعة')
        verbose_name_plural = _('ملفات القاعات')
        ordering = ['display_order']
    
    def __str__(self):
        return f"{self.get_file_type_display()} - {self.venue.name_ar}"
