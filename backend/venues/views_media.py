import os
from rest_framework import status
from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework.permissions import IsAuthenticated
from django.core.files.storage import default_storage
from django.core.files.base import ContentFile
from django.conf import settings
from .models import Venue, VenueImage

@api_view(['POST'])
@permission_classes([IsAuthenticated])
def upload_media(request, venue_id):
    """رفع ملفات للقاعة"""
    try:
        venue = Venue.objects.get(id=venue_id, owner=request.user)
        
        file = request.FILES.get('file')
        file_type = request.data.get('file_type', 'image')
        caption_ar = request.data.get('caption_ar', '')
        caption_en = request.data.get('caption_en', '')
        
        if not file:
            return Response({'error': 'لم يتم رفع أي ملف'}, status=status.HTTP_400_BAD_REQUEST)
        
        # تحقق من حجم الملف
        if file.size > settings.MAX_UPLOAD_SIZE:
            return Response({'error': 'حجم الملف كبير جداً'}, status=status.HTTP_400_BAD_REQUEST)
        
        # حفظ الملف
        file_extension = file.name.split('.')[-1].lower()
        file_name = f"venue_{venue_id}_{int(time.time())}.{file_extension}"
        file_path = default_storage.save(f'media/{file_name}', ContentFile(file.read()))
        file_url = request.build_absolute_uri(default_storage.url(file_path))
        
        # إنشاء سجل الملف
        media = VenueImage.objects.create(
            venue=venue,
            file_type=file_type,
            file_url=file_url,
            caption_ar=caption_ar,
            caption_en=caption_en,
            display_order=VenueImage.objects.filter(venue=venue).count() + 1
        )
        
        return Response({
            'success': True,
            'media': {
                'id': media.id,
                'file_type': media.file_type,
                'file_url': media.file_url,
                'caption_ar': media.caption_ar,
                'caption_en': media.caption_en
            }
        })
        
    except Venue.DoesNotExist:
        return Response({'error': 'القاعة غير موجودة'}, status=status.HTTP_404_NOT_FOUND)
    except Exception as e:
        return Response({'error': str(e)}, status=status.HTTP_400_BAD_REQUEST)

@api_view(['DELETE'])
@permission_classes([IsAuthenticated])
def delete_media(request, media_id):
    """حذف ملف"""
    try:
        media = VenueImage.objects.get(id=media_id, venue__owner=request.user)
        
        # حذف الملف الفعلي (إذا مخزن محلياً)
        if media.file_url.startswith('/media/'):
            file_name = media.file_url.split('/')[-1]
            default_storage.delete(f'media/{file_name}')
        
        media.delete()
        return Response({'success': True, 'message': 'تم حذف الملف'})
        
    except VenueImage.DoesNotExist:
        return Response({'error': 'الملف غير موجود'}, status=status.HTTP_404_NOT_FOUND)