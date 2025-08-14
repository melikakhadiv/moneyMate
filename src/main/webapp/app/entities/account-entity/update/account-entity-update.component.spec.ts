import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { AccountEntityService } from '../service/account-entity.service';
import { IAccountEntity } from '../account-entity.model';
import { AccountEntityFormService } from './account-entity-form.service';

import { AccountEntityUpdateComponent } from './account-entity-update.component';

describe('AccountEntity Management Update Component', () => {
  let comp: AccountEntityUpdateComponent;
  let fixture: ComponentFixture<AccountEntityUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let accountEntityFormService: AccountEntityFormService;
  let accountEntityService: AccountEntityService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [AccountEntityUpdateComponent],
      providers: [
        provideHttpClient(),
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(AccountEntityUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(AccountEntityUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    accountEntityFormService = TestBed.inject(AccountEntityFormService);
    accountEntityService = TestBed.inject(AccountEntityService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const accountEntity: IAccountEntity = { id: 2852 };

      activatedRoute.data = of({ accountEntity });
      comp.ngOnInit();

      expect(comp.accountEntity).toEqual(accountEntity);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAccountEntity>>();
      const accountEntity = { id: 4508 };
      jest.spyOn(accountEntityFormService, 'getAccountEntity').mockReturnValue(accountEntity);
      jest.spyOn(accountEntityService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ accountEntity });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: accountEntity }));
      saveSubject.complete();

      // THEN
      expect(accountEntityFormService.getAccountEntity).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(accountEntityService.update).toHaveBeenCalledWith(expect.objectContaining(accountEntity));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAccountEntity>>();
      const accountEntity = { id: 4508 };
      jest.spyOn(accountEntityFormService, 'getAccountEntity').mockReturnValue({ id: null });
      jest.spyOn(accountEntityService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ accountEntity: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: accountEntity }));
      saveSubject.complete();

      // THEN
      expect(accountEntityFormService.getAccountEntity).toHaveBeenCalled();
      expect(accountEntityService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAccountEntity>>();
      const accountEntity = { id: 4508 };
      jest.spyOn(accountEntityService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ accountEntity });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(accountEntityService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
