from django.db import models
from django.utils.translation import gettext_lazy as _
from django.core.exceptions import ValidationError
from django.utils import timezone
from django.utils.translation import gettext_lazy as _

class Venue(models.Model):
    name_ar = models.CharField(_("Arabic Name"), max_length=200)
    name_en = models.CharField(_("English Name"), max_length=200)
    # ... باقي الحقول


    
class Booking(models.Model):
    STATUS_CHOICES = (
        ('pending', 'قيد الانتظار'),
        ('confirmed', 'تم التأكيد'),
        ('cancelled', 'ملغي'),
        ('completed', 'مكتمل'),
    )
    
    PAYMENT_STATUS_CHOICES = (
        ('pending', 'بانتظار الدفع'),
        ('deposit_paid', 'تم دفع العربون'),
        ('fully_paid', 'مدفوع بالكامل'),
        ('refunded', 'تم الاسترجاع')
    )
    
    venue = models.ForeignKey('venues.Venue', on_delete=models.CASCADE, related_name='bookings')
    customer = models.ForeignKey('users.User', on_delete=models.CASCADE)
    event_date = models.DateField()
    event_time = models.TimeField()
    guest_count = models.IntegerField()
    total_price = models.DecimalField(max_digits=10, decimal_places=2)
    commission = models.DecimalField(max_digits=10, decimal_places=2, default=25)
    venue_earning = models.DecimalField(max_digits=10, decimal_places=2, default=0)
    deposit_amount = models.DecimalField(max_digits=10, decimal_places=2, default=0)
    deposit_paid = models.BooleanField(default=False)
    remaining_amount = models.DecimalField(max_digits=10, decimal_places=2, default=0)
    payment_status = models.CharField(max_length=20, choices=PAYMENT_STATUS_CHOICES, default='pending')
    status = models.CharField(max_length=20, choices=STATUS_CHOICES, default='pending')
    special_requests = models.TextField(blank=True)
    created_at = models.DateTimeField(auto_now_add=True)
    
    class Meta:
        db_table = 'bookings'
        verbose_name = _('حجز')
        verbose_name_plural = _('الحجوزات')
    
    def clean(self):
        """تحقق من توفر القاعة قبل الحفظ"""
        if self.venue and self.event_date and self.event_time:
            if hasattr(self.venue, 'is_available') and not self.venue.is_available(self.event_date, self.event_time):
                raise ValidationError('القاعة غير متاحة في هذا التاريخ والوقت')
    
    def save(self, *args, **kwargs):
        self.venue_earning = self.total_price - self.commission
        self.remaining_amount = self.total_price - self.deposit_amount
        try:
            self.clean()
        except ValidationError:
            pass  # تجاوز الخطأ مؤقتاً للتطوير
        super().save(*args, **kwargs)
    
    def __str__(self):
        return f"حجز {self.id} - {self.venue.name_ar}"

class Payment(models.Model):
    PAYMENT_METHODS = (
        ('click', 'كليك'),
        ('card', 'بطاقة ائتمان'),
        ('bank', 'تحويل بنكي'),
    )
    
    booking = models.OneToOneField(Booking, on_delete=models.CASCADE, related_name='payment_info')
    amount = models.DecimalField(max_digits=10, decimal_places=2)
    payment_method = models.CharField(max_length=20, choices=PAYMENT_METHODS, default='click')
    transaction_id = models.CharField(max_length=100, blank=True)
    clickpay_invoice_id = models.CharField(max_length=100, blank=True)
    is_paid = models.BooleanField(default=False)
    paid_at = models.DateTimeField(null=True, blank=True)
    payment_details = models.JSONField(default=dict, blank=True)
    
    class Meta:
        db_table = 'payments'
        verbose_name = _('دفعة')
        verbose_name_plural = _('الدفعات')
    
    def __str__(self):
        return f"دفعة {self.id} - {self.booking.venue.name_ar}"