from rest_framework import generics, filters
from django.db.models import Q
from .models import Venue
from .serializers import VenueSerializer
from rest_framework import generics


from rest_framework import generics
from .models import Venue
from .serializers import VenueSerializer

class VenueListCreateView(generics.ListCreateAPIView):
    queryset = Venue.objects.all()
    serializer_class = VenueSerializer

class VenueDetailView(generics.RetrieveAPIView):  # تأكد من وجود هذا
    queryset = Venue.objects.all()
    serializer_class = VenueSerializer

class VenueSearchView(generics.ListAPIView):
    serializer_class = VenueSerializer
    
    def get_queryset(self):
        queryset = Venue.objects.filter(is_active=True)
        
        # البحث
        search_query = self.request.query_params.get('search', '')
        if search_query:
            queryset = queryset.filter(
                Q(name_ar__icontains=search_query) |
                Q(name_en__icontains=search_query) |
                Q(description_ar__icontains=search_query) |
                Q(description_en__icontains=search_query) |
                Q(address_ar__icontains=search_query) |
                Q(address_en__icontains=search_query)
            )
        
        # التصفية بالسعر
        min_price = self.request.query_params.get('min_price')
        max_price = self.request.query_params.get('max_price')
        if min_price:
            queryset = queryset.filter(price__gte=min_price)
        if max_price:
            queryset = queryset.filter(price__lte=max_price)
        
        # التصفية بالسعة
        min_capacity = self.request.query_params.get('min_capacity')
        if min_capacity:
            queryset = queryset.filter(capacity__gte=min_capacity)
        
        # التصفية بالميزات
        features = self.request.query_params.get('features')
        if features:
            feature_list = features.split(',')
            for feature in feature_list:
                queryset = queryset.filter(features__contains=[feature])
        
        return queryset