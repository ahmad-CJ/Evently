from django.db import models
from django.utils.translation import gettext_lazy as _

class Venue(models.Model):
    name_ar = models.CharField(_("Arabic Name"), max_length=200)
    name_en = models.CharField(_("English Name"), max_length=200)
    # ... باقي الحقول

