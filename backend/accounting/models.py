from django.db import models
from django.utils.translation import gettext_lazy as _
from django.utils.translation import gettext_lazy as _

class Venue(models.Model):
    name_ar = models.CharField(_("Arabic Name"), max_length=200)
    name_en = models.CharField(_("English Name"), max_length=200)
    # ... باقي الحقول

    
class FinancialRecord(models.Model):
    RECORD_TYPES = (
        ('commission', 'عمولة'),
        ('deposit', 'عربون'),
        ('refund', 'استرجاع'),
        ('payout', 'دفع لملاك القاعات'),
    )
    
    record_type = models.CharField(max_length=20, choices=RECORD_TYPES)
    amount = models.DecimalField(max_digits=10, decimal_places=2)
    booking = models.ForeignKey('bookings.Booking', on_delete=models.CASCADE, null=True, blank=True)
    description = models.TextField()
    created_at = models.DateTimeField(auto_now_add=True)
    
    class Meta:
        db_table = 'financial_records'
        verbose_name = _('سجل مالي')
        verbose_name_plural = _('السجلات المالية')
    
    def __str__(self):
        return f"{self.get_record_type_display()} - {self.amount}"

class Payout(models.Model):
    venue_owner = models.ForeignKey('users.User', on_delete=models.CASCADE)
    amount = models.DecimalField(max_digits=10, decimal_places=2)
    status = models.CharField(max_length=20, choices=[('pending', 'معلق'), ('paid', 'مدفوع')], default='pending')
    payment_date = models.DateField(null=True, blank=True)
    created_at = models.DateTimeField(auto_now_add=True)
    
    class Meta:
        db_table = 'payouts'
        verbose_name = _('دفعة')
        verbose_name_plural = _('الدفعات')