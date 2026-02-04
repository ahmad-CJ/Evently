from rest_framework import serializers
from .models import Venue, VenueImage

class VenueImageSerializer(serializers.ModelSerializer):
    class Meta:
        model = VenueImage
        fields = ['id', 'image_url', 'caption_ar', 'caption_en', 'display_order']

class VenueSerializer(serializers.ModelSerializer):
    images = VenueImageSerializer(many=True, read_only=True)
    features_list = serializers.SerializerMethodField()
    
    class Meta:
        model = Venue
        fields = [
            'id', 'name_ar', 'name_en', 'description_ar', 'description_en',
            'address_ar', 'address_en', 'price', 'capacity', 'latitude',
            'longitude', 'phone', 'email', 'website', 'features',
            'features_list', 'is_active', 'is_featured', 'created_at', 'images'
        ]
    
    def get_features_list(self, obj):
        feature_display = {
            'parking': 'موقف سيارات',
            'ac': 'تكييف',
            'decoration': 'ديكور',
            'catering': 'خدمات طعام',
            'music': 'نظام صوتي',
            'lights': 'إضاءة متطورة',
            'stage': 'منصة',
            'garden': 'حديقة',
        }
        return [feature_display.get(feature, feature) for feature in obj.features]